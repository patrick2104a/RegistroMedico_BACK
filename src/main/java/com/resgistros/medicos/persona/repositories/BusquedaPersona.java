package com.resgistros.medicos.persona.repositories;

import java.util.Arrays;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

/** Búsqueda para cualquier entidad que tenga una persona, como Doctor y Paciente. */
public final class BusquedaPersona {

    private BusquedaPersona() {
    }

    /**
     * Cada palabra debe estar en los nombres, en los apellidos o en el documento.
     * Así "perez alan" encuentra a ALAN PEREZ, y "7654" al que tenga ese número en su DNI.
     */
    public static <T> Specification<T> contiene(String texto) {

        String[] palabras = texto.trim().toLowerCase(Locale.ROOT).split("\\s+");

        return (entidad, query, cb) -> {
            Path<Object> persona = entidad.get("persona");

            return cb.and(Arrays.stream(palabras)
                    .map(palabra -> "%" + escapar(palabra) + "%")
                    .map(patron -> cb.or(
                            cb.like(cb.lower(persona.get("nombres")), patron, '\\'),
                            cb.like(cb.lower(persona.get("apellidos")), patron, '\\'),
                            cb.like(cb.lower(persona.get("numeroDocumento")), patron, '\\')))
                    .toArray(Predicate[]::new));
        };
    }

    // En LIKE, % y _ son comodines: se escapan para buscarlos como texto normal
    private static String escapar(String palabra) {
        return palabra.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

}
