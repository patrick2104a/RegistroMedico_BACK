package com.resgistros.medicos.paciente.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.resgistros.medicos.paciente.model.Paciente;

import jakarta.persistence.LockModeType;


public interface  PacienteRepositorie extends JpaRepository<Paciente,UUID>, JpaSpecificationExecutor<Paciente> {

    boolean existsByPersona_Id(UUID personaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Paciente> findWithLockById(UUID id);

    @Query(value = "SELECT nextval('seq_codigo_paciente')", nativeQuery = true)
    long siguienteNumeroCodigo();

    
}
