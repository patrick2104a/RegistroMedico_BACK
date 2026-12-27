package com.resgistros.medicos.disponibilidad.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.disponibilidad.model.ExcepcionDisponibilidadDoctor;

public interface ExcepcionRepositorie extends JpaRepository<ExcepcionDisponibilidadDoctor, UUID> {

    List<ExcepcionDisponibilidadDoctor> findByDoctor_IdAndFecha(UUID doctorId, LocalDate fecha);

    List<ExcepcionDisponibilidadDoctor> findByDoctor_IdAndFechaBetweenOrderByFechaAscHoraInicioAsc(
            UUID doctorId, LocalDate desde, LocalDate hasta);

    Optional<ExcepcionDisponibilidadDoctor> findByIdAndDoctor_Id(UUID id, UUID doctorId);

}
