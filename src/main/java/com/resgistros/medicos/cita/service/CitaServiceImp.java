package com.resgistros.medicos.cita.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.dto.CitaFiltro;
import com.resgistros.medicos.cita.dto.CitaRequest;
import com.resgistros.medicos.cita.dto.CitaResponse;
import com.resgistros.medicos.cita.dto.ReprogramarRequest;
import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.consulta.repositories.ConsultaRepositorie;
import com.resgistros.medicos.disponibilidad.dto.TurnoResponse;
import com.resgistros.medicos.disponibilidad.service.TurnoService;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.doctor.repositories.DoctorRepositorie;
import com.resgistros.medicos.paciente.model.Paciente;
import com.resgistros.medicos.paciente.repositories.PacienteRepositorie;
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.seguridad.service.Sesion;
import com.resgistros.medicos.seguridad.service.UsuarioActual;
import com.resgistros.medicos.shared.exception.BusinessException;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.usuario.model.Rol;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CitaServiceImp implements CitaService {

    private static final int MAX_PAGE_SIZE = 100;
    @Value("${app.citas.max-dias-reserva}")
    private int maxDiasReserva;

    private final CitaRepositorie citaRepositorie;
    private final DoctorRepositorie doctorRepositorie;
    private final PacienteRepositorie pacienteRepositorie;
    private final TurnoService turnoService;
    private final ConsultaRepositorie consultaRepositorie;
    private final UsuarioActual usuarioActual;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerCita(UUID id) {
        Cita cita = citaRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada"));

        usuarioActual.validarDoctor(cita.getDoctor().getId(), "Solo puede ver sus propias citas");
        return toResponse(cita);
    }

    @Override
    @Transactional
    public CitaResponse reservar(CitaRequest request) {

        Doctor doctor = bloquearDoctor(request.getDoctorId());
        Paciente paciente = bloquearPaciente(request.getPacienteId());

        Cita cita = new Cita();
        cita.setDoctor(doctor);
        cita.setPaciente(paciente);
        cita.setMotivo(request.getMotivo());
        asignarTurno(cita, request.getFecha(), request.getHoraInicio());

        return toResponse(citaRepositorie.save(cita));
    }

    @Override
    @Transactional
    public CitaResponse reprogramar(UUID id, ReprogramarRequest request) {

        Cita cita = bloquearCita(id);

        if (!cita.getEstado().esAbierta())
            throw new ConflictException("No se puede reprogramar una cita " + cita.getEstado());

        validarSinConsulta(cita);

        bloquearDoctor(cita.getDoctor().getId());
        bloquearPaciente(cita.getPaciente().getId());

        asignarTurno(cita, request.getFecha(), request.getHoraInicio());
        // La confirmación era para la hora anterior
        cita.setEstado(EstadoCita.PROGRAMADA);

        return toResponse(citaRepositorie.save(cita));
    }

    @Override
    @Transactional
    public CitaResponse cambiarEstado(UUID id, EstadoCita nuevo) {

        Cita cita = bloquearCita(id);

        if (!cita.getEstado().puedePasarA(nuevo))
            throw new ConflictException("Una cita " + cita.getEstado() + " no puede pasar a " + nuevo);

        validarSinConsulta(cita);

        ZonedDateTime inicio = cita.getFechaHoraInicio().atZone(clock.getZone());

        if (nuevo == EstadoCita.ATENDIDA && LocalDate.now(clock).isBefore(inicio.toLocalDate()))
            throw new BusinessException("No se puede atender una cita antes de su fecha");

        if (nuevo == EstadoCita.NO_ASISTIO && clock.instant().isBefore(cita.getFechaHoraInicio()))
            throw new BusinessException("No se puede marcar inasistencia antes de la hora de la cita");

        cita.setEstado(nuevo);

        return toResponse(citaRepositorie.save(cita));
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<CitaResponse> listPaginated(CitaFiltro filtro) {

        // Un doctor solo ve sus citas, aunque pida las de otro
        Sesion sesion = usuarioActual.obtener();
        if (sesion.rol() == Rol.DOCTOR)
            filtro.setDoctorId(sesion.doctorId());

        int pageNumber = filtro.getPageNumber() == null || filtro.getPageNumber() < 1 ? 1 : filtro.getPageNumber();
        int size = filtro.getPageSize() == null || filtro.getPageSize() < 1 ? 10
                : Math.min(filtro.getPageSize(), MAX_PAGE_SIZE);

        Page<Cita> page = citaRepositorie.findAll(conFiltro(filtro),
                PageRequest.of(pageNumber - 1, size, Sort.by("fechaHoraInicio", "id")));

        PaginationResult<CitaResponse> response = new PaginationResult<>();
        response.setPageNumber(pageNumber);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(page.getTotalElements());
        response.setTotalNumberOfPages(page.getTotalPages());
        response.setData(page.getContent().stream().map(this::toResponse).toList());
        return response;
    }

    // Solo añade a la consulta los filtros que se enviaron
    private Specification<Cita> conFiltro(CitaFiltro filtro) {
        return (cita, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();

            if (filtro.getDoctorId() != null)
                condiciones.add(cb.equal(cita.get("doctor").get("id"), filtro.getDoctorId()));
            if (filtro.getPacienteId() != null)
                condiciones.add(cb.equal(cita.get("paciente").get("id"), filtro.getPacienteId()));
            if (filtro.getEstado() != null)
                condiciones.add(cb.equal(cita.get("estado"), filtro.getEstado()));
            if (filtro.getDesde() != null)
                condiciones.add(cb.greaterThanOrEqualTo(cita.<Instant>get("fechaHoraInicio"),
                        instante(filtro.getDesde(), LocalTime.MIN)));
            if (filtro.getHasta() != null)
                condiciones.add(cb.lessThan(cita.<Instant>get("fechaHoraInicio"),
                        instante(filtro.getHasta().plusDays(1), LocalTime.MIN)));

            return cb.and(condiciones.toArray(Predicate[]::new));
        };
    }

    // Comprueba que el turno esté libre para el doctor y el paciente, y lo pone en
    // la cita
    private void asignarTurno(Cita cita, LocalDate fecha, LocalTime hora) {

        if (fecha.isAfter(LocalDate.now(clock).plusDays(maxDiasReserva))) {

            throw new BusinessException("No se puede agendar una cita a más de "+maxDiasReserva+" días");
        }

        if (!cita.getDoctor().isActivo())
            throw new BusinessException("El doctor no esta activo");

        TurnoResponse turno = turnoService.listarLibres(cita.getDoctor().getId(), fecha, cita.getId())
                .stream()
                .filter(t -> t.getHoraInicio().equals(hora))
                .findFirst()
                .orElseThrow(() -> new ConflictException(
                        "El turno de las " + hora + " del " + fecha + " no esta disponible"));

        Instant inicio = instante(fecha, turno.getHoraInicio());
        Instant fin = instante(fecha, turno.getHoraFin());

        boolean pacienteOcupado = citaRepositorie
                .buscarOcupadasDelPaciente(cita.getPaciente().getId(), inicio, fin)
                .stream()
                .anyMatch(c -> !c.getId().equals(cita.getId()));

        if (pacienteOcupado)
            throw new ConflictException("El paciente ya tiene otra cita a esa hora");

        cita.setFechaHoraInicio(inicio);
        cita.setFechaHoraFin(fin);
    }

    // Si el doctor ya empezó a atender, la cita solo se cierra al finalizar la consulta
    private void validarSinConsulta(Cita cita) {
        if (consultaRepositorie.existsByCita_Id(cita.getId()))
            throw new ConflictException("La cita ya tiene una consulta en curso. Finalice la consulta para cerrarla");
    }

    // Los bloqueos hacen esperar a otra petición sobre los mismos datos hasta que
    // termine esta.
    // Siempre en el mismo orden (cita, doctor, paciente) para que dos peticiones no
    // se esperen entre sí.
    private Cita bloquearCita(UUID id) {
        return citaRepositorie.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada"));
    }

    private Doctor bloquearDoctor(UUID id) {
        return doctorRepositorie.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
    }

    private Paciente bloquearPaciente(UUID id) {
        return pacienteRepositorie.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));
    }

    private Instant instante(LocalDate fecha, LocalTime hora) {
        return fecha.atTime(hora).atZone(clock.getZone()).toInstant();
    }

    private String nombreCompleto(Persona persona) {
        return persona.getNombres() + " " + persona.getApellidos();
    }

    private CitaResponse toResponse(Cita cita) {

        ZonedDateTime inicio = cita.getFechaHoraInicio().atZone(clock.getZone());

        CitaResponse response = new CitaResponse();
        response.setId(cita.getId());
        response.setPacienteId(cita.getPaciente().getId());
        response.setPacienteNombre(nombreCompleto(cita.getPaciente().getPersona()));
        response.setDoctorId(cita.getDoctor().getId());
        response.setDoctorNombre(nombreCompleto(cita.getDoctor().getPersona()));
        response.setFecha(inicio.toLocalDate());
        response.setHoraInicio(inicio.toLocalTime());
        response.setHoraFin(cita.getFechaHoraFin().atZone(clock.getZone()).toLocalTime());
        response.setMotivo(cita.getMotivo());
        response.setEstado(cita.getEstado());
        return response;
    }

}
