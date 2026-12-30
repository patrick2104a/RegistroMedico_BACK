package com.resgistros.medicos.consulta.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Lo que escribe el doctor durante la atención. */
@Data
public class ConsultaRequest {

    @NotBlank(message = "El motivo de la consulta es obligatorio")
    @Size(max = 300, message = "El motivo no debe superar los 300 caracteres")
    private String motivoConsulta;

    private String anamnesis;
    private String examenFisico;
    private String examenAuxiliar;
    private String tratamiento;
    private String observaciones;

}
