package com.resgistros.medicos.triaje.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.model.Cita;
import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.historia.service.HistoriaService;
import com.resgistros.medicos.paciente.model.Paciente;
import com.resgistros.medicos.seguridad.service.UsuarioActual;
import com.resgistros.medicos.shared.exception.BusinessException;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.triaje.dto.MedidasRequest;
import com.resgistros.medicos.triaje.dto.TriajeRequest;
import com.resgistros.medicos.triaje.dto.TriajeResponse;
import com.resgistros.medicos.triaje.model.Triaje;
import com.resgistros.medicos.triaje.repositories.TriajeRepositorie;
import com.resgistros.medicos.usuario.model.Usuario;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TriajeServiceImp implements TriajeService {

    private final TriajeRepositorie triajeRepositorie;
    private final CitaRepositorie citaRepositorie;
    private final HistoriaService historiaService;
    private final UsuarioActual usuarioActual;
    private final Clock clock;

    @Override
    @Transactional
    public TriajeResponse registrar(TriajeRequest request) {

        validarMedidas(request);
        Cita cita = bloquearCitaAbierta(request.getCitaId());

        if (cita.getEstado() == EstadoCita.PROGRAMADA)
            throw new ConflictException("Confirme la cita antes de registrar el triaje");

        LocalDate fechaCita = cita.getFechaHoraInicio().atZone(clock.getZone()).toLocalDate();
        if (LocalDate.now(clock).isBefore(fechaCita))
            throw new BusinessException("No se puede registrar el triaje antes de la fecha de la cita");

        if (triajeRepositorie.existsByCita_Id(cita.getId()))
            throw new ConflictException("La cita ya tiene un triaje");

        Triaje triaje = new Triaje();
        triaje.setCita(cita);
        triaje.setHistoriaClinica(historiaService.obtenerOCrear(cita.getPaciente().getId()));
        triaje.setFechaRegistro(clock.instant());
        triaje.setRegistradoPor(usuarioActual.comoEntidad());
        copiarMedidas(request, triaje);

        return toResponse(triajeRepositorie.save(triaje));
    }

    @Override
    @Transactional(readOnly = true)
    public TriajeResponse obtenerPorCita(UUID citaId) {
        return triajeRepositorie.findByCita_Id(citaId).map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("La cita no tiene triaje"));
    }

    @Override
    @Transactional
    public TriajeResponse modificar(UUID id, MedidasRequest request) {

        validarMedidas(request);
        Triaje triaje = triajeRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Triaje no encontrado"));

        // Al finalizar la consulta la cita pasa a ATENDIDA, y desde ahí ya no se corrige
        bloquearCitaAbierta(triaje.getCita().getId());
        copiarMedidas(request, triaje);
        triaje.setModificadoPor(usuarioActual.comoEntidad());

        return toResponse(triajeRepositorie.save(triaje));
    }

    // Mientras dure esta petición, nadie más puede cancelar la cita ni registrarle otro triaje
    private Cita bloquearCitaAbierta(UUID citaId) {
        Cita cita = citaRepositorie.findWithLockById(citaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada"));

        usuarioActual.validarDoctor(cita.getDoctor().getId(), "Solo puede registrar el triaje de sus propias citas");

        if (!cita.getEstado().esAbierta())
            throw new ConflictException("No se puede registrar ni corregir el triaje de una cita " + cita.getEstado());

        return cita;
    }

    private void validarMedidas(MedidasRequest request) {
        boolean sinMedidas = Stream.of(request.getFrecuenciaCardiaca(), request.getPresionArterial(),
                request.getFrecuenciaRespiratoria(), request.getTemperatura(), request.getSaturacionO2(),
                request.getPesoKg(), request.getTallaM())
                .allMatch(Objects::isNull);

        if (sinMedidas)
            throw new BusinessException("Registre al menos una medida");
    }

    private void copiarMedidas(MedidasRequest request, Triaje triaje) {
        triaje.setFrecuenciaCardiaca(request.getFrecuenciaCardiaca());
        triaje.setPresionArterial(request.getPresionArterial());
        triaje.setFrecuenciaRespiratoria(request.getFrecuenciaRespiratoria());
        triaje.setTemperatura(request.getTemperatura());
        triaje.setSaturacionO2(request.getSaturacionO2());
        triaje.setPesoKg(request.getPesoKg());
        triaje.setTallaM(request.getTallaM());
    
    }

    private TriajeResponse toResponse(Triaje triaje) {

        HistoriaClinica historia = triaje.getHistoriaClinica();
        Paciente paciente = historia.getPaciente();

        TriajeResponse response = new TriajeResponse();
        response.setId(triaje.getId());
        response.setCitaId(triaje.getCita().getId());
        response.setHistoriaClinicaId(historia.getId());
        response.setCodigoHistoria(historia.getCodigoHistoria());
        response.setPacienteId(paciente.getId());
        response.setPacienteNombre(paciente.getPersona().getNombres() + " " + paciente.getPersona().getApellidos());
        response.setFrecuenciaCardiaca(triaje.getFrecuenciaCardiaca());
        response.setPresionArterial(triaje.getPresionArterial());
        response.setFrecuenciaRespiratoria(triaje.getFrecuenciaRespiratoria());
        response.setTemperatura(triaje.getTemperatura());
        response.setSaturacionO2(triaje.getSaturacionO2());
        response.setPesoKg(triaje.getPesoKg());
        response.setTallaM(triaje.getTallaM());
        response.setFechaRegistro(triaje.getFechaRegistro().atZone(clock.getZone()).toLocalDateTime());
        response.setRegistradoPor(nombre(triaje.getRegistradoPor()));
        response.setModificadoPor(nombre(triaje.getModificadoPor()));
        return response;
    }

    private String nombre(Usuario usuario) {
        return usuario == null ? null : usuario.getNombreCompleto();
    }

}
