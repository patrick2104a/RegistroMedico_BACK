package com.resgistros.medicos.cita.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import com.resgistros.medicos.cita.model.EstadoCita;

import lombok.Data;

@Data
public class CitaResponse {

    private UUID id;
    private UUID pacienteId;
    private String pacienteNombre;
    private UUID doctorId;
    private String doctorNombre;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String motivo;
    private EstadoCita estado;

}
