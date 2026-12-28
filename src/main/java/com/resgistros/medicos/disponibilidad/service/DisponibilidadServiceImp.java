package com.resgistros.medicos.disponibilidad.service;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.disponibilidad.dto.DisponibilidadRequest;
import com.resgistros.medicos.disponibilidad.dto.DisponibilidadResponse;
import com.resgistros.medicos.disponibilidad.model.DisponibilidadDoctor;
import com.resgistros.medicos.disponibilidad.model.ExcepcionDisponibilidadDoctor;
import com.resgistros.medicos.disponibilidad.repositories.DisponibilidadRepositorie;
import com.resgistros.medicos.disponibilidad.repositories.ExcepcionRepositorie;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.doctor.repositories.DoctorRepositorie;
import com.resgistros.medicos.shared.exception.BusinessException;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.horario.RangoHorario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DisponibilidadServiceImp implements DisponibilidadService {

    private static final List<String> DIAS = List.of(
            "lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo");

    private final DisponibilidadRepositorie disponibilidadRepositorie;
    private final DoctorRepositorie doctorRepositorie;
    private final ExcepcionRepositorie excepcionRepositorie;
    private final CitaRepositorie citaRepositorie;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<DisponibilidadResponse> listar(UUID doctorId) {

        if (!doctorRepositorie.existsById(doctorId))
            throw new ResourceNotFoundException("Doctor no encontrado");

        return disponibilidadRepositorie
                .findByDoctor_IdAndActivoTrueOrderByDiaSemanaAscHoraInicioAsc(doctorId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<DisponibilidadResponse> guardar(UUID doctorId, List<DisponibilidadRequest> requests) {

        Doctor doctor = bloquearDoctor(doctorId);

        // Se guardan uno a uno para que cada horario se compare también con los anteriores
        // de la lista. Si uno falla, @Transactional deshace todos.
        return requests.stream()
                .map(request -> guardarUno(doctor, request))
                .toList();
    }

    private DisponibilidadResponse guardarUno(Doctor doctor, DisponibilidadRequest request) {

        validarHorario(doctor.getId(), null, request);

        DisponibilidadDoctor disponibilidad = new DisponibilidadDoctor();
        disponibilidad.setDoctor(doctor);
        copiarDatos(request, disponibilidad);

        return toResponse(disponibilidadRepositorie.save(disponibilidad));
    }

    @Override
    @Transactional
    public DisponibilidadResponse modificar(UUID doctorId, UUID id, DisponibilidadRequest request) {

        bloquearDoctor(doctorId);
        DisponibilidadDoctor disponibilidad = buscar(doctorId, id);
        validarHorario(doctorId, id, request);
        validarCitas(disponibilidad, request);

        copiarDatos(request, disponibilidad);

        return toResponse(disponibilidadRepositorie.save(disponibilidad));
    }

    // No se borra la fila porque puede haber citas que la referencian
    @Override
    @Transactional
    public void desactivar(UUID doctorId, UUID id) {

        bloquearDoctor(doctorId);
        DisponibilidadDoctor disponibilidad = buscar(doctorId, id);
        validarCitas(disponibilidad, null);

        disponibilidad.setActivo(false);
        disponibilidadRepositorie.save(disponibilidad);
    }

    // Hace esperar a otra petición del mismo doctor (otro horario o una cita nueva),
    // para que no se guarden dos horarios que chocan ni una cita fuera del horario
    private Doctor bloquearDoctor(UUID doctorId) {
        return doctorRepositorie.findWithLockById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
    }

    private DisponibilidadDoctor buscar(UUID doctorId, UUID id) {
        return disponibilidadRepositorie.findByIdAndDoctor_IdAndActivoTrue(id, doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Disponibilidad no encontrada"));
    }

    // idActual es null al crear; al modificar evita que el horario choque consigo mismo
    private void validarHorario(UUID doctorId, UUID idActual, DisponibilidadRequest request) {

        String horario = "El horario del " + DIAS.get(request.getDiaSemana() - 1)
                + " de " + request.getHoraInicio() + " a " + request.getHoraFin();

        if (!request.getHoraFin().isAfter(request.getHoraInicio()))
            throw new BusinessException(horario + " no es valido: la hora de fin debe ser mayor que la de inicio");

        RangoHorario nuevo = new RangoHorario(request.getHoraInicio(), request.getHoraFin());

        if (nuevo.minutos() < request.getDuracionMinutos())
            throw new BusinessException(horario + " es mas corto que la duracion de una cita");

        boolean choca = disponibilidadRepositorie
                .findByDoctor_IdAndDiaSemanaAndActivoTrue(doctorId, request.getDiaSemana())
                .stream()
                .filter(d -> !d.getId().equals(idActual))
                .anyMatch(d -> nuevo.chocaCon(new RangoHorario(d.getHoraInicio(), d.getHoraFin())));

        if (choca)
            throw new ConflictException(horario + " choca con otro del mismo dia");
    }

    // No se cambia ni se quita un horario si deja fuera citas por atender.
    // nuevo es null cuando el horario se elimina
    private void validarCitas(DisponibilidadDoctor actual, DisponibilidadRequest nuevo) {

        List<Cita> afectadas = citaRepositorie
                .findByDoctor_IdAndEstadoInAndFechaHoraFinAfterOrderByFechaHoraInicioAsc(
                        actual.getDoctor().getId(),
                        List.of(EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA),
                        clock.instant())
                .stream()
                .filter(c -> cubre(c, actual.getDiaSemana(), rango(actual)))
                .filter(c -> nuevo == null || !cubre(c, nuevo.getDiaSemana(),
                        new RangoHorario(nuevo.getHoraInicio(), nuevo.getHoraFin())))
                .filter(c -> !esDeHorarioEspecial(c))
                .toList();

        if (afectadas.isEmpty())
            return;

        ZonedDateTime primera = afectadas.getFirst().getFechaHoraInicio().atZone(clock.getZone());

        throw new ConflictException("No se puede " + (nuevo == null ? "eliminar" : "cambiar")
                + " el horario: citas pendientes que quedarian fuera: " + afectadas.size()
                + ". La primera es el " + primera.toLocalDate() + " a las " + primera.toLocalTime()
                + ". Reprogramelas o cancelelas primero");
    }

    private boolean cubre(Cita cita, Integer diaSemana, RangoHorario horario) {

        ZonedDateTime inicio = cita.getFechaHoraInicio().atZone(clock.getZone());
        ZonedDateTime fin = cita.getFechaHoraFin().atZone(clock.getZone());

        return inicio.getDayOfWeek().getValue() == diaSemana
                && horario.contiene(new RangoHorario(inicio.toLocalTime(), fin.toLocalTime()));
    }

    // Con el día habitual bloqueado, la cita salió de las horas adicionales y no de este horario
    private boolean esDeHorarioEspecial(Cita cita) {
        return excepcionRepositorie
                .findByDoctor_IdAndFecha(cita.getDoctor().getId(),
                        cita.getFechaHoraInicio().atZone(clock.getZone()).toLocalDate())
                .stream()
                .anyMatch(ExcepcionDisponibilidadDoctor::esDiaCompleto);
    }

    private RangoHorario rango(DisponibilidadDoctor disponibilidad) {
        return new RangoHorario(disponibilidad.getHoraInicio(), disponibilidad.getHoraFin());
    }

    private void copiarDatos(DisponibilidadRequest request, DisponibilidadDoctor disponibilidad) {
        disponibilidad.setDiaSemana(request.getDiaSemana());
        disponibilidad.setHoraInicio(request.getHoraInicio());
        disponibilidad.setHoraFin(request.getHoraFin());
        disponibilidad.setDuracionMinutos(request.getDuracionMinutos());
    }

    private DisponibilidadResponse toResponse(DisponibilidadDoctor disponibilidad) {
        DisponibilidadResponse response = new DisponibilidadResponse();
        response.setId(disponibilidad.getId());
        response.setDoctorId(disponibilidad.getDoctor().getId());
        response.setDiaSemana(disponibilidad.getDiaSemana());
        response.setHoraInicio(disponibilidad.getHoraInicio());
        response.setHoraFin(disponibilidad.getHoraFin());
        response.setDuracionMinutos(disponibilidad.getDuracionMinutos());
        return response;
    }

}
