package com.resgistros.medicos.historia.repositories;

import java.util.Optional;
import java.util.UUID;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.resgistros.medicos.historia.model.HistoriaClinica;

public interface  HistoriaRepositorie extends JpaRepository<HistoriaClinica,UUID> {

    Page<HistoriaClinica> findByCodigoHistoriaContainingIgnoreCase(String codigo, Pageable pageable);

    boolean existsByPaciente_Id(UUID pacienteId);

    Optional<HistoriaClinica> findByPaciente_Id(UUID pacienteId);

    @Query(value = "SELECT nextval('seq_codigo_historia')", nativeQuery = true)
    long siguienteNumeroCodigo();
    
}
