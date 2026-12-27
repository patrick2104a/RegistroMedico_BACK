package com.resgistros.medicos.cita.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CitaRequest {

    @NotNull(message = "El id del paciente es obligatorio")
    private UUID pacienteId;

    @NotNull(message = "El id del doctor es obligatorio")
    private UUID doctorId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @Size(max = 300, message = "El motivo no debe superar los 300 caracteres")
    private String motivo;

}
