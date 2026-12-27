package com.resgistros.medicos.disponibilidad.model;

import java.util.UUID;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class DisponibilidadDoctor {

    @Id 
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;
    
}
