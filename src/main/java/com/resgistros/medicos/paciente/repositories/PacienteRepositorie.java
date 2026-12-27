package com.resgistros.medicos.paciente.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.paciente.model.Paciente;


public interface  PacienteRepositorie extends JpaRepository<Paciente,UUID>{

    Page<Paciente> findByPersona_NombresContainingIgnoreCase(String nombres, Pageable pageable);

    
}
