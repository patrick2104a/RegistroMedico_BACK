package com.resgistros.medicos.doctor.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.resgistros.medicos.doctor.model.Doctor;

import jakarta.persistence.LockModeType;

public interface  DoctorRepositorie extends JpaRepository<Doctor,UUID>{

    Page<Doctor> findByPersona_NombresContainingIgnoreCase(String nombres, Pageable pageable);

    boolean existsByPersona_Id(UUID personaId);

    boolean existsByNumeroColegiatura(String numeroColegiatura);

    boolean existsByNumeroColegiaturaAndIdNot(String numeroColegiatura, UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Doctor> findWithLockById(UUID id);
    
}   
