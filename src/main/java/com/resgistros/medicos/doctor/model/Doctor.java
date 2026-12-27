package com.resgistros.medicos.doctor.model;

import java.util.UUID;

import com.resgistros.medicos.persona.model.Persona;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "doctor")
@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class Doctor {

    @Id 
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @OneToOne(cascade = CascadeType.PERSIST) 
    @JoinColumn(name = "persona_id")
    private Persona persona;
    private String numeroColegiatura;
    private String especialidad;
    private boolean activo = true;
    
}
