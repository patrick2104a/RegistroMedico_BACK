package com.resgistros.medicos.reporte.dto;

import java.util.UUID;

public record AtencionesDoctor(UUID doctorId, String doctorNombre, String especialidad, long total) {
}
