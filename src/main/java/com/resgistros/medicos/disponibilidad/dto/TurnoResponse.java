package com.resgistros.medicos.disponibilidad.dto;

import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TurnoResponse {

    private LocalTime horaInicio;
    private LocalTime horaFin;

}
