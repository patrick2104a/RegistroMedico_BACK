package com.resgistros.medicos.cita.repositories;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.cita.model.EstadoCita;

import jakarta.persistence.LockModeType;

public interface CitaRepositorie extends JpaRepository<Cita, UUID>, JpaSpecificationExecutor<Cita> {

    /** Citas del doctor que ocupan algún momento entre desde y hasta. Las canceladas no ocupan. */
    @Query("""
            SELECT c FROM Cita c
            WHERE c.doctor.id = :doctorId
              AND c.estado <> com.resgistros.medicos.cita.model.EstadoCita.CANCELADA
              AND c.fechaHoraInicio < :hasta
              AND c.fechaHoraFin > :desde
            """)
    List<Cita> buscarOcupadas(UUID doctorId, Instant desde, Instant hasta);

    @Query("""
            SELECT c FROM Cita c
            WHERE c.paciente.id = :pacienteId
              AND c.estado <> com.resgistros.medicos.cita.model.EstadoCita.CANCELADA
              AND c.fechaHoraInicio < :hasta
              AND c.fechaHoraFin > :desde
            """)
    List<Cita> buscarOcupadasDelPaciente(UUID pacienteId, Instant desde, Instant hasta);

    boolean existsByDoctor_IdAndEstadoInAndFechaHoraFinAfter(
            UUID doctorId, Collection<EstadoCita> estados, Instant momento);

    List<Cita> findByDoctor_IdAndEstadoInAndFechaHoraFinAfterOrderByFechaHoraInicioAsc(
            UUID doctorId, Collection<EstadoCita> estados, Instant momento);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cita> findWithLockById(UUID id);

    // Trae doctor y paciente en la misma consulta en vez de una consulta por cada cita
    @Override
    @EntityGraph(attributePaths = { "doctor.persona", "paciente.persona" })
    Page<Cita> findAll(Specification<Cita> filtro, Pageable pageable);

}
