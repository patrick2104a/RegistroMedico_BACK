package com.resgistros.medicos.historia.model;

import java.time.LocalDate;
import java.util.UUID;

import com.resgistros.medicos.paciente.model.Paciente;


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
@Table (name = "historia_clinica")
@Getter 
@Setter 
@AllArgsConstructor 
@NoArgsConstructor 
public class HistoriaClinica {

    @Id 
    @GeneratedValue(strategy = GenerationType.UUID) 
    private UUID id;

    @OneToOne 
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    private String codigoHistoria;
    private LocalDate fechaApertura;
    private String observaciones;
   

    
}
