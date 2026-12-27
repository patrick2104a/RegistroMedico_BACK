package com.resgistros.medicos.cita.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.resgistros.medicos.cita.model.Cita;

public interface CitaRepositorie extends JpaRepository<Cita, UUID> {

    /** Citas del doctor que ocupan algún momento entre desde y hasta. Las canceladas no ocupan. */
    @Query("""
            SELECT c FROM Cita c
            WHERE c.doctor.id = :doctorId
              AND c.estado <> com.resgistros.medicos.cita.model.EstadoCita.CANCELADA
              AND c.fechaHoraInicio < :hasta
              AND c.fechaHoraFin > :desde
            """)
    List<Cita> buscarOcupadas(UUID doctorId, Instant desde, Instant hasta);

}
