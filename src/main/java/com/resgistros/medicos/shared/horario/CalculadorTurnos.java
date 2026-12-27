package com.resgistros.medicos.shared.horario;

import java.util.List;
import java.util.stream.LongStream;

/** Operaciones con turnos. Igual que RangoHorario, no conoce doctores ni citas. */
public final class CalculadorTurnos {

    private CalculadorTurnos() {
    }

    /** 08:00-09:15 en turnos de 30 minutos: 08:00-08:30 y 08:30-09:00. Lo que sobra no se usa. */
    public static List<RangoHorario> dividir(RangoHorario rango, int duracionMinutos) {

        return LongStream.range(0, rango.minutos() / duracionMinutos)
                .mapToObj(i -> rango.inicio().plusMinutes(i * duracionMinutos))
                .map(inicio -> new RangoHorario(inicio, inicio.plusMinutes(duracionMinutos)))
                .toList();
    }

    /** Devuelve los turnos que no chocan con ninguno de los rangos ocupados. */
    public static List<RangoHorario> quitar(List<RangoHorario> turnos, List<RangoHorario> ocupados) {

        return turnos.stream()
                .filter(turno -> ocupados.stream().noneMatch(turno::chocaCon))
                .toList();
    }

}
