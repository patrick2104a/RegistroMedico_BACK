package com.resgistros.medicos.reporte.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.diagnostico.model.TipoDiagnostico;
import com.resgistros.medicos.reporte.dto.AtencionesDoctor;
import com.resgistros.medicos.reporte.dto.Conteo;
import com.resgistros.medicos.reporte.dto.DiagnosticoFrecuente;
import com.resgistros.medicos.reporte.dto.PacientesReporte;
import com.resgistros.medicos.reporte.dto.ReporteFiltro;
import com.resgistros.medicos.reporte.repositories.ReporteRepositorie;
import com.resgistros.medicos.seguridad.service.Sesion;
import com.resgistros.medicos.seguridad.service.UsuarioActual;
import com.resgistros.medicos.shared.exception.BusinessException;
import com.resgistros.medicos.usuario.model.Rol;

import lombok.RequiredArgsConstructor;

/**
 * Para agregar un reporte: una consulta en ReporteRepositorie, un método aquí que empiece
 * con periodo(filtro) y su endpoint en ReporteController. Los demás no se tocan.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteServiceImp implements ReporteService {

    private static final Limit MAX_DIAGNOSTICOS = Limit.of(10);

    private final ReporteRepositorie reporteRepositorie;
    private final UsuarioActual usuarioActual;
    private final Clock clock;

    @Override
    public PacientesReporte pacientes(ReporteFiltro filtro) {
        Periodo p = periodo(filtro);
        long atendidos = reporteRepositorie.contarPacientes(p.desde(), p.hasta(), p.doctorId());
        long continuadores = reporteRepositorie.contarContinuadores(p.desde(), p.hasta(), p.doctorId());
        return new PacientesReporte(atendidos, atendidos - continuadores, continuadores);
    }

    @Override
    public List<Conteo> tiposDiagnostico(ReporteFiltro filtro) {
        Periodo p = periodo(filtro);
        return conCeros(TipoDiagnostico.values(),
                reporteRepositorie.contarTiposDiagnostico(p.desde(), p.hasta(), p.doctorId()));
    }

    @Override
    public List<DiagnosticoFrecuente> diagnosticosFrecuentes(ReporteFiltro filtro) {
        Periodo p = periodo(filtro);
        return reporteRepositorie.buscarDiagnosticosFrecuentes(p.desde(), p.hasta(), p.doctorId(), MAX_DIAGNOSTICOS);
    }

    @Override
    public List<Conteo> citas(ReporteFiltro filtro) {
        Periodo p = periodo(filtro);
        return conCeros(EstadoCita.values(),
                reporteRepositorie.contarCitas(p.desde(), p.hasta(), p.doctorId()));
    }

    @Override
    public List<AtencionesDoctor> doctores(ReporteFiltro filtro) {
        Periodo p = periodo(filtro);
        return reporteRepositorie.contarAtencionesPorDoctor(p.desde(), p.hasta(), p.doctorId());
    }

    /** El filtro ya revisado. "hasta" es el inicio del día siguiente, para incluir el último día completo. */
    private record Periodo(Instant desde, Instant hasta, UUID doctorId) {
    }

    private Periodo periodo(ReporteFiltro filtro) {

        LocalDate hasta = filtro.getHasta() == null ? LocalDate.now(clock) : filtro.getHasta();
        LocalDate desde = filtro.getDesde() == null ? hasta.withDayOfMonth(1) : filtro.getDesde();

        if (desde.isAfter(hasta))
            throw new BusinessException("La fecha desde no puede ser posterior a la fecha hasta");

        if (desde.getYear() < 1900 || hasta.getYear() > 2200)
            throw new BusinessException("Las fechas del reporte no son validas");

        // Un doctor solo ve sus números, aunque pida los de otro
        Sesion sesion = usuarioActual.obtener();
        UUID doctorId = sesion.rol() == Rol.DOCTOR ? sesion.doctorId() : filtro.getDoctorId();

        return new Periodo(inicioDelDia(desde), inicioDelDia(hasta.plusDays(1)), doctorId);
    }

    private Instant inicioDelDia(LocalDate fecha) {
        return fecha.atStartOfDay(clock.getZone()).toInstant();
    }

    // La base no devuelve lo que no tiene registros; aquí se agrega con 0 y siempre en el mismo orden
    private List<Conteo> conCeros(Enum<?>[] valores, List<Conteo> conteos) {
        Map<String, Long> totales = conteos.stream().collect(Collectors.toMap(Conteo::nombre, Conteo::total));
        return Stream.of(valores)
                .map(valor -> new Conteo(valor.name(), totales.getOrDefault(valor.name(), 0L)))
                .toList();
    }

}
