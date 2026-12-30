package com.resgistros.medicos.consulta.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.resgistros.medicos.consulta.model.EstadoConsulta;

import lombok.Data;

@Data
public class ConsultaResponse {

    private UUID id;
    private EstadoConsulta estado;
    private UUID citaId;
    private UUID triajeId;
    private UUID historiaClinicaId;
    private String codigoHistoria;
    private UUID pacienteId;
    private String pacienteNombre;
    private UUID doctorId;
    private String doctorNombre;
    private String motivoConsulta;
    private String anamnesis;
    private String examenFisico;
    private String examenAuxiliar;
    private String tratamiento;
    private String observaciones;
    private LocalDateTime fechaAtencion;
    private LocalDateTime finalizadoEn;
    private String iniciadoPor;
    private String modificadoPor;
    private String finalizadoPor;

}
