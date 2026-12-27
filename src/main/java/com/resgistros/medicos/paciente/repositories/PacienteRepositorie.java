package com.resgistros.medicos.paciente.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.resgistros.medicos.paciente.model.Paciente;


public interface  PacienteRepositorie extends JpaRepository<Paciente,UUID>{

    Page<Paciente> findByPersona_NombresContainingIgnoreCase(String nombres, Pageable pageable);

    boolean existsByPersona_Id(UUID personaId);

    @Query(value = "SELECT nextval('seq_codigo_paciente')", nativeQuery = true)
    long siguienteNumeroCodigo();

    
}
