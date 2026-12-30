package com.resgistros.medicos.triaje.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.triaje.model.Triaje;

public interface TriajeRepositorie extends JpaRepository<Triaje, UUID> {

    boolean existsByCita_Id(UUID citaId);

    Optional<Triaje> findByCita_Id(UUID citaId);

}
