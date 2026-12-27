package com.resgistros.medicos.doctor.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.resgistros.medicos.doctor.model.Doctor;

public interface  DoctorRepositorie extends JpaRepository<Doctor,UUID>{

    Page<Doctor> findByPersona_NombresContainingIgnoreCase(String nombres, Pageable pageable);
    
}   
