package com.resgistros.medicos.disponibilidad.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ExcepcionRequest {

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "Debe indicar si la excepcion bloquea o agrega horas")
    private Boolean bloqueado;

    private LocalTime horaInicio;

    private LocalTime horaFin;

    @Min(value = 5, message = "La duracion de la cita debe ser de al menos 5 minutos")
    private Integer duracionMinutos;

    @Size(max = 250, message = "El motivo no debe superar los 250 caracteres")
    private String motivo;

}
