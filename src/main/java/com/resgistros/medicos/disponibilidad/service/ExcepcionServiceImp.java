package com.resgistros.medicos.disponibilidad.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.disponibilidad.dto.ExcepcionRequest;
import com.resgistros.medicos.disponibilidad.dto.ExcepcionResponse;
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
public class ExcepcionServiceImp implements ExcepcionService {

    private final ExcepcionRepositorie excepcionRepositorie;
    private final DisponibilidadRepositorie disponibilidadRepositorie;
    private final DoctorRepositorie doctorRepositorie;
    private final CitaRepositorie citaRepositorie;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<ExcepcionResponse> listar(UUID doctorId, LocalDate desde, LocalDate hasta) {

        if (!doctorRepositorie.existsById(doctorId))
            throw new ResourceNotFoundException("Doctor no encontrado");

        LocalDate inicio = desde != null ? desde : LocalDate.now(clock);
        LocalDate fin = hasta != null ? hasta : inicio.plusYears(1);

        return excepcionRepositorie
                .findByDoctor_IdAndFechaBetweenOrderByFechaAscHoraInicioAsc(doctorId, inicio, fin)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<ExcepcionResponse> guardar(UUID doctorId, List<ExcepcionRequest> requests) {

        Doctor doctor = bloquearDoctor(doctorId);

        return requests.stream()
                .map(request -> guardarUna(doctor, request))
                .toList();
    }

    @Override
    @Transactional
    public void eliminar(UUID doctorId, UUID id) {

        bloquearDoctor(doctorId);
        ExcepcionDisponibilidadDoctor excepcion = excepcionRepositorie.findByIdAndDoctor_Id(id, doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Excepcion no encontrada"));

        // Quitar un bloqueo libera horas; quitar horas adicionales puede dejar citas fuera
        if (!excepcion.isBloqueado())
            validarSinCitas(doctorId, excepcion.getFecha(), excepcion.getHoraInicio(), excepcion.getHoraFin(),
                    "No se pueden eliminar las horas adicionales del ");

        excepcionRepositorie.delete(excepcion);
    }

    // Hace esperar a otra petición del mismo doctor, por ejemplo una cita nueva
    private Doctor bloquearDoctor(UUID doctorId) {
        return doctorRepositorie.findWithLockById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
    }

    private ExcepcionResponse guardarUna(Doctor doctor, ExcepcionRequest request) {

        validarDatos(request);

        List<ExcepcionDisponibilidadDoctor> delDia = excepcionRepositorie
                .findByDoctor_IdAndFecha(doctor.getId(), request.getFecha());

        if (request.getHoraInicio() == null)
            validarDiaCompleto(request, delDia);
        else
            validarTramo(doctor.getId(), request, delDia);

        if (request.getBloqueado())
            validarSinCitas(doctor.getId(), request.getFecha(), request.getHoraInicio(), request.getHoraFin(),
                    "No se puede bloquear el ");

        ExcepcionDisponibilidadDoctor excepcion = new ExcepcionDisponibilidadDoctor();
        excepcion.setDoctor(doctor);
        excepcion.setFecha(request.getFecha());
        excepcion.setBloqueado(request.getBloqueado());
        excepcion.setHoraInicio(request.getHoraInicio());
        excepcion.setHoraFin(request.getHoraFin());
        excepcion.setDuracionMinutos(request.getDuracionMinutos());
        excepcion.setMotivo(request.getMotivo());

        return toResponse(excepcionRepositorie.save(excepcion));
    }

    // Reglas que dependen solo de los datos enviados
    private void validarDatos(ExcepcionRequest request) {

        String excepcion = "La excepcion del " + request.getFecha();

        if ((request.getHoraInicio() == null) != (request.getHoraFin() == null))
            throw new BusinessException(excepcion + " debe tener hora de inicio y de fin, o ninguna");

        if (request.getHoraInicio() != null && !request.getHoraFin().isAfter(request.getHoraInicio()))
            throw new BusinessException(excepcion + " no es valida: la hora de fin debe ser mayor que la de inicio");

        if (request.getBloqueado()) {
            if (request.getDuracionMinutos() != null)
                throw new BusinessException(excepcion + " es un bloqueo y no lleva duracion de cita");
            return;
        }

        if (request.getHoraInicio() == null || request.getDuracionMinutos() == null)
            throw new BusinessException(excepcion + " agrega horas: indique inicio, fin y duracion de la cita");

        if (rango(request).minutos() < request.getDuracionMinutos())
            throw new BusinessException(excepcion + " es mas corta que la duracion de una cita");
    }

    private void validarDiaCompleto(ExcepcionRequest request, List<ExcepcionDisponibilidadDoctor> delDia) {

        if (delDia.stream().anyMatch(ExcepcionDisponibilidadDoctor::esDiaCompleto))
            throw new ConflictException("El dia " + request.getFecha() + " ya esta bloqueado");

        if (delDia.stream().anyMatch(e -> !e.isBloqueado()))
            throw new ConflictException("El dia " + request.getFecha()
                    + " tiene horas adicionales; eliminelas antes de bloquearlo");
    }

    private void validarTramo(UUID doctorId, ExcepcionRequest request, List<ExcepcionDisponibilidadDoctor> delDia) {

        RangoHorario nuevo = rango(request);
        boolean diaBloqueado = delDia.stream().anyMatch(ExcepcionDisponibilidadDoctor::esDiaCompleto);

        if (request.getBloqueado() && diaBloqueado)
            throw new ConflictException("El dia " + request.getFecha() + " ya esta bloqueado");

        boolean chocaConExcepcion = delDia.stream()
                .filter(e -> !e.esDiaCompleto() && e.isBloqueado() == request.getBloqueado())
                .anyMatch(e -> nuevo.chocaCon(new RangoHorario(e.getHoraInicio(), e.getHoraFin())));

        if (chocaConExcepcion)
            throw new ConflictException("La excepcion del " + request.getFecha() + " de " + request.getHoraInicio()
                    + " a " + request.getHoraFin() + " choca con otra del mismo tipo");

        // Con el día bloqueado el horario habitual no cuenta: así se define un horario especial
        if (request.getBloqueado() || diaBloqueado)
            return;

        boolean chocaConHabitual = disponibilidadRepositorie
                .findByDoctor_IdAndDiaSemanaAndActivoTrue(doctorId, request.getFecha().getDayOfWeek().getValue())
                .stream()
                .anyMatch(d -> nuevo.chocaCon(new RangoHorario(d.getHoraInicio(), d.getHoraFin())));

        if (chocaConHabitual)
            throw new ConflictException("El doctor ya atiende en ese horario el " + request.getFecha());
    }

    // No se quitan horas con citas por atender: el paciente llegaría y el doctor no estaría
    private void validarSinCitas(UUID doctorId, LocalDate fecha, LocalTime inicio, LocalTime fin, String accion) {

        boolean diaCompleto = inicio == null;

        Instant desde = diaCompleto ? instante(fecha, LocalTime.MIN) : instante(fecha, inicio);
        Instant hasta = diaCompleto ? instante(fecha.plusDays(1), LocalTime.MIN) : instante(fecha, fin);

        long pendientes = citaRepositorie.buscarOcupadas(doctorId, desde, hasta)
                .stream()
                .filter(c -> c.getEstado().esAbierta() && c.getFechaHoraFin().isAfter(clock.instant()))
                .count();

        if (pendientes > 0)
            throw new ConflictException(accion + fecha + ": citas pendientes en ese horario: "
                    + pendientes + ". Reprogramelas o cancelelas primero");
    }

    private Instant instante(LocalDate fecha, LocalTime hora) {
        return fecha.atTime(hora).atZone(clock.getZone()).toInstant();
    }

    private RangoHorario rango(ExcepcionRequest request) {
        return new RangoHorario(request.getHoraInicio(), request.getHoraFin());
    }

    private ExcepcionResponse toResponse(ExcepcionDisponibilidadDoctor excepcion) {
        ExcepcionResponse response = new ExcepcionResponse();
        response.setId(excepcion.getId());
        response.setDoctorId(excepcion.getDoctor().getId());
        response.setFecha(excepcion.getFecha());
        response.setBloqueado(excepcion.isBloqueado());
        response.setHoraInicio(excepcion.getHoraInicio());
        response.setHoraFin(excepcion.getHoraFin());
        response.setDuracionMinutos(excepcion.getDuracionMinutos());
        response.setMotivo(excepcion.getMotivo());
        return response;
    }

}
