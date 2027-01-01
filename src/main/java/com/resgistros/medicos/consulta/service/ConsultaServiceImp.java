package com.resgistros.medicos.consulta.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.consulta.dto.ConsultaRequest;
import com.resgistros.medicos.consulta.dto.ConsultaResponse;
import com.resgistros.medicos.consulta.dto.IniciarConsultaRequest;
import com.resgistros.medicos.consulta.model.Consulta;
import com.resgistros.medicos.consulta.model.EstadoConsulta;
import com.resgistros.medicos.consulta.repositories.ConsultaRepositorie;
import com.resgistros.medicos.diagnostico.repositories.DiagnosticoRepositorie;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.historia.service.HistoriaService;
import com.resgistros.medicos.paciente.model.Paciente;
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.seguridad.service.UsuarioActual;
import com.resgistros.medicos.shared.exception.BusinessException;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.triaje.repositories.TriajeRepositorie;
import com.resgistros.medicos.usuario.model.Usuario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ConsultaServiceImp implements ConsultaService {

    private final ConsultaRepositorie consultaRepositorie;
    private final CitaRepositorie citaRepositorie;
    private final TriajeRepositorie triajeRepositorie;
    private final DiagnosticoRepositorie diagnosticoRepositorie;
    private final HistoriaService historiaService;
    private final UsuarioActual usuarioActual;
    private final Clock clock;

    @Override
    @Transactional
    public ConsultaResponse iniciar(IniciarConsultaRequest request) {

        Cita cita = bloquearCita(request.getCitaId());
        validarQueSeaSuya(cita.getDoctor());

        if (consultaRepositorie.existsByCita_Id(cita.getId()))
            throw new ConflictException("La cita ya tiene una consulta");

        if (cita.getEstado() == EstadoCita.PROGRAMADA)
            throw new ConflictException("Confirme la cita antes de iniciar la consulta");

        if (!cita.getEstado().esAbierta())
            throw new ConflictException("No se puede iniciar la consulta de una cita " + cita.getEstado());

        LocalDate fechaCita = cita.getFechaHoraInicio().atZone(clock.getZone()).toLocalDate();
        if (LocalDate.now(clock).isBefore(fechaCita))
            throw new BusinessException("No se puede iniciar la consulta antes de la fecha de la cita");

        Consulta consulta = new Consulta();
        consulta.setCita(cita);
        consulta.setDoctor(cita.getDoctor());
        consulta.setHistoriaClinica(historiaService.obtenerOCrear(cita.getPaciente().getId()));
        consulta.setMotivoConsulta(request.getMotivoConsulta());
        consulta.setFechaAtencion(clock.instant());
        consulta.setIniciadoPor(usuarioActual.comoEntidad());
        enlazarTriaje(consulta);

        return toResponse(consultaRepositorie.save(consulta));
    }

    @Override
    @Transactional(readOnly = true)
    public ConsultaResponse obtenerConsulta(UUID id) {
        return consultaRepositorie.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public ConsultaResponse obtenerPorCita(UUID citaId) {
        return consultaRepositorie.findByCita_Id(citaId).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("La cita no tiene consulta"));
    }

    @Override
    @Transactional
    public ConsultaResponse modificar(UUID id, ConsultaRequest request) {

        Consulta consulta = bloquearEnCurso(id);

        consulta.setMotivoConsulta(request.getMotivoConsulta());
        consulta.setAnamnesis(request.getAnamnesis());
        consulta.setExamenFisico(request.getExamenFisico());
        consulta.setExamenAuxiliar(request.getExamenAuxiliar());
        consulta.setTratamiento(request.getTratamiento());
        consulta.setObservaciones(request.getObservaciones());
        consulta.setModificadoPor(usuarioActual.comoEntidad());

        return toResponse(consultaRepositorie.save(consulta));
    }

    // Todo en la misma transacción: o se cierran la consulta y la cita, o ninguna
    @Override
    @Transactional
    public ConsultaResponse finalizar(UUID id) {

        Consulta consulta = bloquearEnCurso(id);

        if (!diagnosticoRepositorie.existsByConsulta_IdAndPrincipalTrue(id))
            throw new ConflictException("Agregue el diagnostico principal antes de finalizar la consulta");

        Cita cita = bloquearCita(consulta.getCita().getId());

        enlazarTriaje(consulta);
        consulta.setEstado(EstadoConsulta.FINALIZADA);
        consulta.setFinalizadoEn(clock.instant());
        consulta.setFinalizadoPor(usuarioActual.comoEntidad());
        cita.setEstado(EstadoCita.ATENDIDA);

        citaRepositorie.save(cita);
        return toResponse(consultaRepositorie.save(consulta));
    }

    // Se llama al iniciar y al finalizar, por si el triaje se registró con la consulta ya iniciada
    private void enlazarTriaje(Consulta consulta) {
        if (consulta.getTriaje() == null)
            triajeRepositorie.findByCita_Id(consulta.getCita().getId()).ifPresent(consulta::setTriaje);
    }

    @Override
    @Transactional
    public Consulta bloquearEnCurso(UUID id) {
        Consulta consulta = consultaRepositorie.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta no encontrada"));

        validarQueSeaSuya(consulta.getDoctor());

        if (consulta.getEstado() == EstadoConsulta.FINALIZADA)
            throw new ConflictException("La consulta ya esta finalizada y no se puede modificar");

        return consulta;
    }

    private void validarQueSeaSuya(Doctor doctor) {
        usuarioActual.validarDoctor(doctor.getId(), "Solo el doctor de la cita puede atenderla");
    }

    private Cita bloquearCita(UUID id) {
        return citaRepositorie.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada"));
    }

    private String nombreCompleto(Persona persona) {
        return persona.getNombres() + " " + persona.getApellidos();
    }

    private LocalDateTime fechaLocal(Instant momento) {
        return momento == null ? null : momento.atZone(clock.getZone()).toLocalDateTime();
    }

    private ConsultaResponse toResponse(Consulta consulta) {

        HistoriaClinica historia = consulta.getHistoriaClinica();
        Paciente paciente = historia.getPaciente();

        ConsultaResponse response = new ConsultaResponse();
        response.setId(consulta.getId());
        response.setEstado(consulta.getEstado());
        response.setCitaId(consulta.getCita().getId());
        response.setTriajeId(consulta.getTriaje() == null ? null : consulta.getTriaje().getId());
        response.setHistoriaClinicaId(historia.getId());
        response.setCodigoHistoria(historia.getCodigoHistoria());
        response.setPacienteId(paciente.getId());
        response.setPacienteNombre(nombreCompleto(paciente.getPersona()));
        response.setDoctorId(consulta.getDoctor().getId());
        response.setDoctorNombre(nombreCompleto(consulta.getDoctor().getPersona()));
        response.setMotivoConsulta(consulta.getMotivoConsulta());
        response.setAnamnesis(consulta.getAnamnesis());
        response.setExamenFisico(consulta.getExamenFisico());
        response.setExamenAuxiliar(consulta.getExamenAuxiliar());
        response.setTratamiento(consulta.getTratamiento());
        response.setObservaciones(consulta.getObservaciones());
        response.setFechaAtencion(fechaLocal(consulta.getFechaAtencion()));
        response.setFinalizadoEn(fechaLocal(consulta.getFinalizadoEn()));
        response.setIniciadoPor(nombre(consulta.getIniciadoPor()));
        response.setModificadoPor(nombre(consulta.getModificadoPor()));
        response.setFinalizadoPor(nombre(consulta.getFinalizadoPor()));
        return response;
    }

    private String nombre(Usuario usuario) {
        return usuario == null ? null : usuario.getNombreCompleto();
    }

}
