package com.resgistros.medicos.disponibilidad.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.disponibilidad.dto.TurnoResponse;
import com.resgistros.medicos.disponibilidad.model.ExcepcionDisponibilidadDoctor;
import com.resgistros.medicos.disponibilidad.repositories.DisponibilidadRepositorie;
import com.resgistros.medicos.disponibilidad.repositories.ExcepcionRepositorie;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.doctor.repositories.DoctorRepositorie;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.horario.CalculadorTurnos;
import com.resgistros.medicos.shared.horario.RangoHorario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TurnoServiceImp implements TurnoService {

    private final DoctorRepositorie doctorRepositorie;
    private final DisponibilidadRepositorie disponibilidadRepositorie;
    private final ExcepcionRepositorie excepcionRepositorie;
    private final CitaRepositorie citaRepositorie;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<TurnoResponse> listarLibres(UUID doctorId, LocalDate fecha, UUID citaIgnoradaId) {

        Doctor doctor = doctorRepositorie.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        if (!doctor.isActivo())
            return List.of();

        List<ExcepcionDisponibilidadDoctor> excepciones = excepcionRepositorie
                .findByDoctor_IdAndFecha(doctorId, fecha);

        // 1. Horario habitual, salvo que el día completo esté bloqueado
        boolean diaBloqueado = excepciones.stream().anyMatch(ExcepcionDisponibilidadDoctor::esDiaCompleto);
        List<RangoHorario> habituales = diaBloqueado ? List.of() : turnosHabituales(doctorId, fecha);

        // 2. Quitar las horas bloqueadas
        List<RangoHorario> bloqueos = excepciones.stream()
                .filter(e -> e.isBloqueado() && !e.esDiaCompleto())
                .map(e -> new RangoHorario(e.getHoraInicio(), e.getHoraFin()))
                .toList();
        habituales = CalculadorTurnos.quitar(habituales, bloqueos);

        // 3. Sumar las horas adicionales que no repitan un turno habitual
        List<RangoHorario> adicionales = CalculadorTurnos.quitar(turnosAdicionales(excepciones), bloqueos);
        List<RangoHorario> turnos = new ArrayList<>(habituales);
        turnos.addAll(CalculadorTurnos.quitar(adicionales, habituales));

        // 4. Quitar los que ya pasaron y los que tienen cita
        Instant ahora = clock.instant();
        List<Cita> citas = citaRepositorie.buscarOcupadas(doctorId,
                instante(fecha, LocalTime.MIN), instante(fecha.plusDays(1), LocalTime.MIN))
                .stream()
                .filter(c -> !c.getId().equals(citaIgnoradaId))
                .toList();

        return turnos.stream()
                .filter(t -> instante(fecha, t.inicio()).isAfter(ahora))
                .filter(t -> citas.stream().noneMatch(c -> ocupa(c, fecha, t)))
                .sorted(Comparator.comparing(RangoHorario::inicio))
                .map(t -> new TurnoResponse(t.inicio(), t.fin()))
                .toList();
    }

    private List<RangoHorario> turnosHabituales(UUID doctorId, LocalDate fecha) {
        return disponibilidadRepositorie
                .findByDoctor_IdAndDiaSemanaAndActivoTrue(doctorId, fecha.getDayOfWeek().getValue())
                .stream()
                .flatMap(d -> CalculadorTurnos.dividir(
                        new RangoHorario(d.getHoraInicio(), d.getHoraFin()), d.getDuracionMinutos()).stream())
                .toList();
    }

    private List<RangoHorario> turnosAdicionales(List<ExcepcionDisponibilidadDoctor> excepciones) {
        return excepciones.stream()
                .filter(e -> !e.isBloqueado())
                .flatMap(e -> CalculadorTurnos.dividir(
                        new RangoHorario(e.getHoraInicio(), e.getHoraFin()), e.getDuracionMinutos()).stream())
                .toList();
    }

    // La misma regla de choque, con fecha y hora completas
    private boolean ocupa(Cita cita, LocalDate fecha, RangoHorario turno) {
        return cita.getFechaHoraInicio().isBefore(instante(fecha, turno.fin()))
                && instante(fecha, turno.inicio()).isBefore(cita.getFechaHoraFin());
    }

    // Convierte la hora de la clínica en un momento exacto, que es como se guardan las citas
    private Instant instante(LocalDate fecha, LocalTime hora) {
        return fecha.atTime(hora).atZone(clock.getZone()).toInstant();
    }

}
