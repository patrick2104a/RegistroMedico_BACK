package com.resgistros.medicos.consulta.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.consulta.model.Consulta;
import com.resgistros.medicos.consulta.model.EstadoConsulta;
import com.resgistros.medicos.consulta.repositories.ConsultaRepositorie;
import com.resgistros.medicos.diagnostico.model.ConsultaDiagnostico;
import com.resgistros.medicos.diagnostico.repositories.DiagnosticoRepositorie;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.triaje.model.Triaje;

import lombok.RequiredArgsConstructor;

/** Genera el PDF de una consulta finalizada. No se guarda: se crea cada vez que se pide. */
@Service
@RequiredArgsConstructor
public class ConsultaPdfService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ConsultaRepositorie consultaRepositorie;
    private final DiagnosticoRepositorie diagnosticoRepositorie;
    private final Clock clock;

    @Transactional(readOnly = true)
    public byte[] generar(UUID id) {

        Consulta consulta = consultaRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta no encontrada"));

        if (consulta.getEstado() != EstadoConsulta.FINALIZADA)
            throw new ConflictException("Finalice la consulta antes de generar el PDF");

        List<ConsultaDiagnostico> diagnosticos = diagnosticoRepositorie
                .findByConsulta_IdOrderByPrincipalDescCreadoEnAsc(id);

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try (Document pdf = new Document(PageSize.A4, 50, 50, 50, 50)) {
            PdfWriter escritor = PdfWriter.getInstance(pdf, salida);
            pdf.open();
            new Hoja(pdf, escritor).escribir(consulta, diagnosticos);
        }
        return salida.toByteArray();
    }

    private String fechaHora(Instant momento) {
        return momento == null ? null : momento.atZone(clock.getZone()).format(FECHA_HORA);
    }

    /** Lo que se escribe en un PDF. Se crea una por cada PDF, para no compartir las letras entre peticiones. */
    private class Hoja {

        // Espacio mínimo para un título y las primeras líneas de su texto
        private static final float ESPACIO_MINIMO = 70;

        private final Document pdf;
        private final PdfWriter escritor;
        private final Font normal = new Font(letra("Regular"), 10);
        private final Font negrita = new Font(letra("Bold"), 10);
        private final Font seccion = new Font(letra("Bold"), 12);
        private final Font titulo = new Font(letra("Bold"), 16);

        Hoja(Document pdf, PdfWriter escritor) {
            this.pdf = pdf;
            this.escritor = escritor;
        }

        void escribir(Consulta consulta, List<ConsultaDiagnostico> diagnosticos) {

            HistoriaClinica historia = consulta.getHistoriaClinica();
            Persona paciente = historia.getPaciente().getPersona();
            Doctor doctor = consulta.getDoctor();

            pdf.add(new Paragraph("Consulta médica", titulo));

            seccion("Paciente");
            PdfPTable datos = tabla();
            dato(datos, "Nombre", nombre(paciente));
            dato(datos, "Documento", paciente.getNumeroDocumento());
            dato(datos, "Historia clínica", historia.getCodigoHistoria());
            dato(datos, "Fecha de nacimiento",
                    paciente.getFechaNacimiento() == null ? null : paciente.getFechaNacimiento().format(FECHA));
            pdf.add(datos);

            seccion("Atención");
            datos = tabla();
            dato(datos, "Doctor", nombre(doctor.getPersona()));
            dato(datos, "Especialidad", doctor.getEspecialidad());
            dato(datos, "N.º de colegiatura", doctor.getNumeroColegiatura());
            dato(datos, "Inicio", fechaHora(consulta.getFechaAtencion()));
            dato(datos, "Finalización", fechaHora(consulta.getFinalizadoEn()));
            pdf.add(datos);

            seccion("Triaje");
            triaje(consulta.getTriaje());

            campo("Motivo de la consulta", consulta.getMotivoConsulta());
            campo("Anamnesis", consulta.getAnamnesis());
            campo("Examen físico", consulta.getExamenFisico());
            campo("Examen auxiliar", consulta.getExamenAuxiliar());

            seccion("Diagnósticos");
            diagnosticos.forEach(this::diagnostico);

            campo("Tratamiento", consulta.getTratamiento());
            campo("Observaciones", consulta.getObservaciones());
        }

        private void triaje(Triaje triaje) {
            if (triaje == null) {
                pdf.add(new Paragraph("Sin triaje", normal));
                return;
            }
            PdfPTable datos = tabla();
            dato(datos, "Presión arterial", medida(triaje.getPresionArterial(), "mmHg"));
            dato(datos, "Frecuencia cardiaca", medida(triaje.getFrecuenciaCardiaca(), "lat/min"));
            dato(datos, "Frecuencia respiratoria", medida(triaje.getFrecuenciaRespiratoria(), "resp/min"));
            dato(datos, "Temperatura", medida(triaje.getTemperatura(), "°C"));
            dato(datos, "Saturación de oxígeno", medida(triaje.getSaturacionO2(), "%"));
            dato(datos, "Peso", medida(triaje.getPesoKg(), "kg"));
            dato(datos, "Talla", medida(triaje.getTallaM(), "m"));
            pdf.add(datos);
        }

        private void diagnostico(ConsultaDiagnostico diagnostico) {
            Paragraph linea = new Paragraph();
            linea.setSpacingAfter(4);
            linea.add(new Phrase(diagnostico.getCie10().getClave() + " ", negrita));

            String detalle = diagnostico.getCie10().getDescripcion();
            if (diagnostico.isPrincipal())
                detalle += " - PRINCIPAL";
            if (diagnostico.getTipoDiagnostico() != null)
                detalle += " - " + diagnostico.getTipoDiagnostico();
            if (!vacio(diagnostico.getObservacion()))
                detalle += "\n" + diagnostico.getObservacion();

            linea.add(new Phrase(limpiar(detalle), normal));
            pdf.add(linea);
        }

        private void seccion(String nombre) {
            // Evita que el título quede al final de una hoja y su texto en la siguiente
            if (escritor.getVerticalPosition(false) - pdf.bottom() < ESPACIO_MINIMO)
                pdf.newPage();

            Paragraph parrafo = new Paragraph(nombre, seccion);
            parrafo.setSpacingBefore(4);
            pdf.add(parrafo);
        }

        private void campo(String nombre, String texto) {
            seccion(nombre);
            pdf.add(new Paragraph(valor(texto), normal));
        }

        private PdfPTable tabla() {
            PdfPTable tabla = new PdfPTable(new float[] { 1, 2 });
            tabla.setWidthPercentage(100);
            tabla.setSpacingBefore(6);
            return tabla;
        }

        private void dato(PdfPTable tabla, String nombre, String texto) {
            tabla.addCell(celda(nombre, negrita));
            tabla.addCell(celda(valor(texto), normal));
        }

        private PdfPCell celda(String texto, Font letra) {
            PdfPCell celda = new PdfPCell(new Phrase(texto, letra));
            celda.setPadding(4);
            celda.setBorderWidth(0.5f);
            return celda;
        }

    }

    private String nombre(Persona persona) {
        return persona.getNombres() + " " + persona.getApellidos();
    }

    private String medida(Object cantidad, String unidad) {
        return cantidad == null ? null : cantidad + " " + unidad;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    // Se escribe "No registrado" para que se note que el dato falta, y no que el PDF salió mal
    private String valor(String texto) {
        return vacio(texto) ? "No registrado" : limpiar(texto);
    }

    private String limpiar(String texto) {
        return texto.replace("\r\n", "\n").replace("\t", "    ");
    }

    // Las letras normales de un PDF no tienen símbolos como ≥ y los borran sin avisar; esta sí los tiene
    private BaseFont letra(String estilo) {
        try {
            return BaseFont.createFont("liberation/LiberationSans-" + estilo + ".ttf",
                    BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (IOException e) {
            throw new IllegalStateException("No se encontro la letra del PDF", e);
        }
    }

}
