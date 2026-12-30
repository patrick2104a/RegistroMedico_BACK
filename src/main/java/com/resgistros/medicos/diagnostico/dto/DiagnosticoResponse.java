package com.resgistros.medicos.diagnostico.dto;

import java.util.UUID;

import com.resgistros.medicos.diagnostico.model.TipoDiagnostico;

import lombok.Data;

@Data
public class DiagnosticoResponse {

    private UUID id;
    private Integer cie10Id;
    private String clave;
    private String descripcion;
    private Boolean esPrincipal;
    private TipoDiagnostico tipoDiagnostico;
    private String observacion;

}
