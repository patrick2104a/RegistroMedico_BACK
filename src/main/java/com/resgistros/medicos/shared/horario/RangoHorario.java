package com.resgistros.medicos.shared.horario;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Un tramo de horas dentro de un mismo día. No conoce doctores ni citas,
 * así que sirve para cualquier sistema que maneje horarios.
 */
public record RangoHorario(LocalTime inicio, LocalTime fin) {

    public RangoHorario {
        if (!fin.isAfter(inicio))
            throw new IllegalArgumentException("La hora de fin debe ser mayor que la hora de inicio");
    }

    /** 08:00-09:00 choca con 08:30-09:30, pero no con 09:00-10:00. */
    public boolean chocaCon(RangoHorario otro) {
        return inicio.isBefore(otro.fin) && otro.inicio.isBefore(fin);
    }

    public long minutos() {
        return Duration.between(inicio, fin).toMinutes();
    }

}
