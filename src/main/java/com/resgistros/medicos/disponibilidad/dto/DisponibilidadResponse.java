package com.resgistros.medicos.disponibilidad.dto;

import java.time.LocalTime;
import java.util.UUID;

import lombok.Data;

@Data
public class DisponibilidadResponse {

    private UUID id;
    private UUID doctorId;
    private Integer diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer duracionMinutos;

}
