package com.resgistros.medicos.disponibilidad.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DisponibilidadRequest {

    @NotNull(message = "El dia de la semana es obligatorio")
    @Min(value = 1, message = "El dia de la semana debe estar entre 1 (lunes) y 7 (domingo)")
    @Max(value = 7, message = "El dia de la semana debe estar entre 1 (lunes) y 7 (domingo)")
    private Integer diaSemana;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    @NotNull(message = "La duracion de la cita es obligatoria")
    @Min(value = 5, message = "La duracion de la cita debe ser de al menos 5 minutos")
    private Integer duracionMinutos;

}
