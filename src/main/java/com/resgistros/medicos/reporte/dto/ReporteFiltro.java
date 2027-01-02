package com.resgistros.medicos.reporte.dto;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

/** Lo usan todos los reportes. Sin fechas, toma desde el primer día del mes hasta hoy. */
@Data
public class ReporteFiltro {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    private UUID doctorId;

}
