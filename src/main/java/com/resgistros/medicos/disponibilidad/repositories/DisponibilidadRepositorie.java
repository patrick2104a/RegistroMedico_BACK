package com.resgistros.medicos.disponibilidad.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.disponibilidad.model.DisponibilidadDoctor;

public interface DisponibilidadRepositorie extends JpaRepository<DisponibilidadDoctor, UUID> {

    List<DisponibilidadDoctor> findByDoctor_IdAndActivoTrueOrderByDiaSemanaAscHoraInicioAsc(UUID doctorId);

    List<DisponibilidadDoctor> findByDoctor_IdAndDiaSemanaAndActivoTrue(UUID doctorId, Integer diaSemana);

    Optional<DisponibilidadDoctor> findByIdAndDoctor_IdAndActivoTrue(UUID id, UUID doctorId);

}
