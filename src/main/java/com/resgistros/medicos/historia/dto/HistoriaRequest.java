package com.resgistros.medicos.historia.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data 
public class HistoriaRequest {

    private UUID pacienteId;
    private LocalDate fechaApertura;
    private String observaciones;
    
}
