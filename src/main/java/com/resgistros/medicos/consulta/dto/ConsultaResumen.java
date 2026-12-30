package com.resgistros.medicos.consulta.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.resgistros.medicos.consulta.model.EstadoConsulta;

import lombok.Data;

/** Una fila del historial del paciente. El detalle se pide con el id de la consulta. */
@Data
public class ConsultaResumen {

    private UUID id;
    private LocalDateTime fechaAtencion;
    private EstadoConsulta estado;
    private UUID doctorId;
    private String doctorNombre;
    private String especialidad;
    private String motivoConsulta;
    // Son null mientras la consulta no tenga diagnóstico principal
    private String diagnosticoClave;
    private String diagnosticoDescripcion;

}
