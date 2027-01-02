package com.resgistros.medicos.reporte.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import com.resgistros.medicos.consulta.model.Consulta;
import com.resgistros.medicos.reporte.dto.AtencionesDoctor;
import com.resgistros.medicos.reporte.dto.Conteo;
import com.resgistros.medicos.reporte.dto.DiagnosticoFrecuente;

/**
 * Solo cuenta, no modifica nada. En todas las consultas:
 * - "desde" se incluye y "hasta" no.
 * - Con doctorId en null, el coalesce compara el doctor consigo mismo y así entran todos.
 */
public interface ReporteRepositorie extends Repository<Consulta, UUID> {

    @Query("""
            SELECT COUNT(DISTINCT c.historiaClinica.id) FROM Consulta c
            WHERE c.estado = com.resgistros.medicos.consulta.model.EstadoConsulta.FINALIZADA
              AND c.fechaAtencion >= :desde AND c.fechaAtencion < :hasta
              AND c.doctor.id = COALESCE(:doctorId, c.doctor.id)
            """)
    long contarPacientes(Instant desde, Instant hasta, UUID doctorId);

    // Los que ya tenían una atención antes de "desde", aunque fuera con otro doctor
    @Query("""
            SELECT COUNT(DISTINCT c.historiaClinica.id) FROM Consulta c
            WHERE c.estado = com.resgistros.medicos.consulta.model.EstadoConsulta.FINALIZADA
              AND c.fechaAtencion >= :desde AND c.fechaAtencion < :hasta
              AND c.doctor.id = COALESCE(:doctorId, c.doctor.id)
              AND EXISTS (
                  SELECT 1 FROM Consulta anterior
                  WHERE anterior.historiaClinica.id = c.historiaClinica.id
                    AND anterior.estado = com.resgistros.medicos.consulta.model.EstadoConsulta.FINALIZADA
                    AND anterior.fechaAtencion < :desde)
            """)
    long contarContinuadores(Instant desde, Instant hasta, UUID doctorId);

    @Query("""
            SELECT new com.resgistros.medicos.reporte.dto.Conteo(CAST(d.tipoDiagnostico AS string), COUNT(d))
            FROM ConsultaDiagnostico d JOIN d.consulta c
            WHERE c.estado = com.resgistros.medicos.consulta.model.EstadoConsulta.FINALIZADA
              AND c.fechaAtencion >= :desde AND c.fechaAtencion < :hasta
              AND c.doctor.id = COALESCE(:doctorId, c.doctor.id)
            GROUP BY d.tipoDiagnostico
            """)
    List<Conteo> contarTiposDiagnostico(Instant desde, Instant hasta, UUID doctorId);

    @Query("""
            SELECT new com.resgistros.medicos.reporte.dto.DiagnosticoFrecuente(e.clave, e.descripcion, COUNT(d))
            FROM ConsultaDiagnostico d JOIN d.consulta c JOIN d.cie10 e
            WHERE c.estado = com.resgistros.medicos.consulta.model.EstadoConsulta.FINALIZADA
              AND c.fechaAtencion >= :desde AND c.fechaAtencion < :hasta
              AND c.doctor.id = COALESCE(:doctorId, c.doctor.id)
            GROUP BY e.id, e.clave, e.descripcion
            ORDER BY COUNT(d) DESC, e.clave
            """)
    List<DiagnosticoFrecuente> buscarDiagnosticosFrecuentes(Instant desde, Instant hasta, UUID doctorId, Limit limite);

    @Query("""
            SELECT new com.resgistros.medicos.reporte.dto.Conteo(CAST(c.estado AS string), COUNT(c))
            FROM Cita c
            WHERE c.fechaHoraInicio >= :desde AND c.fechaHoraInicio < :hasta
              AND c.doctor.id = COALESCE(:doctorId, c.doctor.id)
            GROUP BY c.estado
            """)
    List<Conteo> contarCitas(Instant desde, Instant hasta, UUID doctorId);

    @Query("""
            SELECT new com.resgistros.medicos.reporte.dto.AtencionesDoctor(
                d.id, CONCAT(p.nombres, ' ', p.apellidos), d.especialidad, COUNT(c))
            FROM Consulta c JOIN c.doctor d JOIN d.persona p
            WHERE c.estado = com.resgistros.medicos.consulta.model.EstadoConsulta.FINALIZADA
              AND c.fechaAtencion >= :desde AND c.fechaAtencion < :hasta
              AND d.id = COALESCE(:doctorId, d.id)
            GROUP BY d.id, p.nombres, p.apellidos, d.especialidad
            ORDER BY COUNT(c) DESC, p.apellidos, p.nombres, d.id
            """)
    List<AtencionesDoctor> contarAtencionesPorDoctor(Instant desde, Instant hasta, UUID doctorId);

}
