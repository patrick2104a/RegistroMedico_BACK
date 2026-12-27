package com.resgistros.medicos.disponibilidad.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.disponibilidad.dto.DisponibilidadRequest;
import com.resgistros.medicos.disponibilidad.dto.DisponibilidadResponse;
import com.resgistros.medicos.disponibilidad.model.DisponibilidadDoctor;
import com.resgistros.medicos.disponibilidad.repositories.DisponibilidadRepositorie;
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

        copiarDatos(request, disponibilidad);

        return toResponse(disponibilidadRepositorie.save(disponibilidad));
    }

    // No se borra la fila porque puede haber citas que la referencian
    @Override
    @Transactional
    public void desactivar(UUID doctorId, UUID id) {

        DisponibilidadDoctor disponibilidad = buscar(doctorId, id);
        disponibilidad.setActivo(false);
        disponibilidadRepositorie.save(disponibilidad);
    }

    // Hace esperar a otra petición que cambie el horario del mismo doctor a la vez,
    // para que no se guarden dos horarios que chocan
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
