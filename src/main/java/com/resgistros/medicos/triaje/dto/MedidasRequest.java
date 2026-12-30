package com.resgistros.medicos.triaje.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * Lo que se mide en el triaje. Se usa tal cual para corregir (PUT).
 * Los rangos solo evitan errores al escribir, no indican si el valor es sano.
 */
@Getter
@Setter
public class MedidasRequest {

    @Min(value = 20, message = "La frecuencia cardiaca debe estar entre 20 y 300")
    @Max(value = 300, message = "La frecuencia cardiaca debe estar entre 20 y 300")
    private Short frecuenciaCardiaca;

    @Pattern(regexp = "\\d{2,3}/\\d{2,3}", message = "La presion arterial debe tener el formato 120/80")
    private String presionArterial;

    @Min(value = 5, message = "La frecuencia respiratoria debe estar entre 5 y 100")
    @Max(value = 100, message = "La frecuencia respiratoria debe estar entre 5 y 100")
    private Short frecuenciaRespiratoria;

    @DecimalMin(value = "30", message = "La temperatura debe estar entre 30 y 45")
    @DecimalMax(value = "45", message = "La temperatura debe estar entre 30 y 45")
    @Digits(integer = 3, fraction = 1, message = "La temperatura debe tener como maximo 1 decimal")
    private BigDecimal temperatura;

    @Min(value = 0, message = "La saturacion debe estar entre 0 y 100")
    @Max(value = 100, message = "La saturacion debe estar entre 0 y 100")
    private Short saturacionO2;

    @DecimalMin(value = "0.3", message = "El peso debe estar entre 0.3 y 500 kg")
    @DecimalMax(value = "500", message = "El peso debe estar entre 0.3 y 500 kg")
    @Digits(integer = 3, fraction = 2, message = "El peso debe tener como maximo 2 decimales")
    private BigDecimal pesoKg;

    @DecimalMin(value = "0.21", message = "La talla debe estar en metros, entre 0.21 y 2.6")
    @DecimalMax(value = "2.6", message = "La talla debe estar en metros, entre 0.21 y 2.6")
    @Digits(integer = 3, fraction = 2, message = "La talla debe tener como maximo 2 decimales")
    private BigDecimal tallaM;

    

}
