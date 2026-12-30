package com.resgistros.medicos.seguridad.service;

import java.util.UUID;

import com.resgistros.medicos.usuario.model.Rol;

/** La persona que hace la petición. doctorId es null si no es doctor. */
public record Sesion(UUID id, Rol rol, UUID doctorId) {
}
