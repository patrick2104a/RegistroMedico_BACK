package com.resgistros.medicos.historia.dto;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data 
public class HistoriaResponse {

    private UUID id;
    private UUID pacienteId;
    private String codigoHistoria;
    private LocalDate fechaApertura;
    private String observaciones;
    
}
