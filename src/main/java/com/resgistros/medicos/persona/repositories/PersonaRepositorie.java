package com.resgistros.medicos.persona.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.persona.model.Persona;




public interface  PersonaRepositorie extends  JpaRepository<Persona,UUID>{

    
    Page<Persona> findByNombresContainingIgnoreCase(String nombres, Pageable pageable);

    Optional<Persona> findByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumento(String numeroDocumento);

    boolean existsByNumeroDocumentoAndIdNot(String numeroDocumento, UUID id);
}
