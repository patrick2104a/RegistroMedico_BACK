package com.resgistros.medicos.disponibilidad.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import lombok.Data;

@Data
public class ExcepcionResponse {

    private UUID id;
    private UUID doctorId;
    private LocalDate fecha;
    private boolean bloqueado;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer duracionMinutos;
    private String motivo;

}
