package com.resgistros.medicos.cie10.repositories;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.resgistros.medicos.cie10.model.Cie10;

import jakarta.persistence.criteria.Predicate;

public final class BusquedaCie10 {

    private BusquedaCie10() {
    }

    /**
     * Cada palabra debe estar en la descripción o ser el inicio de la clave.
     * El catálogo no tiene tildes ni puntos: "cólera" encuentra COLERA y "k29.7" encuentra K297.
     */
    public static Specification<Cie10> contiene(String texto) {

        String[] palabras = sinTildes(texto.trim().toLowerCase(Locale.ROOT)).split("\\s+");

        return (cie10, query, cb) -> cb.and(Arrays.stream(palabras)
                .map(palabra -> cb.or(
                        cb.like(cb.lower(cie10.get("clave")), patron(palabra.replace(".", "")) + "%", '\\'),
                        cb.like(cb.lower(cie10.get("descripcion")), "%" + patron(palabra) + "%", '\\')))
                .toArray(Predicate[]::new));
    }

    // Separa cada letra de su tilde o diéresis y quita solo esas marcas; la ñ se conserva
    private static String sinTildes(String texto) {
        String separado = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("[\\u0301\\u0308]", "");
        return Normalizer.normalize(separado, Normalizer.Form.NFC);
    }

    // En LIKE, % y _ son comodines: se escapan para buscarlos como texto normal.
    // La ñ sí se cambia por _ para encontrar la palabra aunque el catálogo la tenga con n.
    private static String patron(String palabra) {
        return palabra.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("ñ", "_");
    }

}
