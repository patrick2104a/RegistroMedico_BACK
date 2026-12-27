package com.resgistros.medicos.historia.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data 
public class HistoriaRequest {

    @NotNull(message = "El id del paciente es obligatorio")
    private UUID pacienteId;
    private LocalDate fechaApertura;
    private String observaciones;
    
}
