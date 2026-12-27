package com.resgistros.medicos.cita.dto;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import com.resgistros.medicos.cita.model.EstadoCita;

import lombok.Data;

/** Todos los filtros son opcionales y se pueden combinar. */
@Data
public class CitaFiltro {

    private UUID doctorId;
    private UUID pacienteId;
    private EstadoCita estado;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    private Integer pageNumber;
    private Integer pageSize;

}
