package com.resgistros.medicos.triaje.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class TriajeResponse {

    private UUID id;
    private UUID citaId;
    private UUID historiaClinicaId;
    private String codigoHistoria;
    private UUID pacienteId;
    private String pacienteNombre;
    private Short frecuenciaCardiaca;
    private String presionArterial;
    private Short frecuenciaRespiratoria;
    private BigDecimal temperatura;
    private Short saturacionO2;
    private BigDecimal pesoKg;
    private BigDecimal tallaM;
    private LocalDateTime fechaRegistro;
    private String registradoPor;
    private String modificadoPor;

}
