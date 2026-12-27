package com.resgistros.medicos.persona.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.persona.model.Persona;




public interface  PersonaRepositorie extends  JpaRepository<Persona,UUID>{

    
    Page<Persona> findByNombresContainingIgnoreCase(String nombres, Pageable pageable);

    boolean existsByNumeroDocumento(String numeroDocumento);
}
