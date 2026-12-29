package com.resgistros.medicos.doctor.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cita.model.EstadoCita;
import com.resgistros.medicos.cita.repositories.CitaRepositorie;
import com.resgistros.medicos.doctor.dto.DoctorRequest;
import com.resgistros.medicos.doctor.dto.DoctorResponse;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.doctor.repositories.DoctorRepositorie;
import com.resgistros.medicos.persona.repositories.BusquedaPersona;
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.persona.service.PersonaService;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DoctorServiceImp implements DoctorService {

    private final DoctorRepositorie doctorRepositorie;
    private final CitaRepositorie citaRepositorie;
    private final PersonaService personaService;
    private final Clock clock;
    private final ModelMapper modelMapper;

    @Override
    public DoctorResponse obtenerDoctor(UUID id) {

        return doctorRepositorie.findById(id).map(p -> modelMapper.map(p, DoctorResponse.class))
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));
    }

    @Override
    @Transactional
    public DoctorResponse guardarDoctor(DoctorRequest doctorRequest) {

        Persona persona = personaService.obtenerOCrearPersona(doctorRequest.getPersonaRequest());

        if (doctorRepositorie.existsByPersona_Id(persona.getId()))
            throw new ConflictException("El doctor ya esta registrado");

        if (doctorRepositorie.existsByNumeroColegiatura(doctorRequest.getNumeroColegiatura()))
            throw new ConflictException("El numero de colegiatura ya esta registrado");

        Doctor doctor = new Doctor();
        doctor.setPersona(persona);
        doctor.setNumeroColegiatura(doctorRequest.getNumeroColegiatura());
        doctor.setEspecialidad(doctorRequest.getEspecialidad());

        Doctor guardado = doctorRepositorie.save(doctor);

        return modelMapper.map(guardado, DoctorResponse.class);

    }

    @Override
    public PaginationResult<DoctorResponse> listPaginated(PaginationRequest request) {
       int pageNumber = (request.getPageNumber() == null || request.getPageNumber() < 1) ? 1
                : request.getPageNumber();
        int size = (request.getPageSize() == null || request.getPageSize() < 1) ? 10 : request.getPageSize();

        int page = pageNumber - 1;

        Sort sort = Sort.unsorted();
        if (request.getOrderBy() != null && !request.getOrderBy().isBlank()) {
            sort = Boolean.TRUE.equals(request.getOrderAsc())
                    ? Sort.by(request.getOrderBy()).ascending()
                    : Sort.by(request.getOrderBy()).descending();
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Doctor> pageResult;

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            pageResult = doctorRepositorie
                    .findAll(BusquedaPersona.contiene(request.getSearch()), pageable);
        } else {
            pageResult = doctorRepositorie.findAll(pageable);
        }

        PaginationResult<DoctorResponse> response = new PaginationResult<>();

        response.setPageNumber(pageNumber);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(pageResult.getTotalElements());
        response.setTotalNumberOfPages(pageResult.getTotalPages());
        response.setData(
                pageResult.getContent()
                        .stream()
                        .map(m -> modelMapper.map(m, DoctorResponse.class))
                        .toList());

        return response;
    }

    @Override
    @Transactional
    public DoctorResponse cambiarEstado(UUID id, boolean activo) {

        // Con bloqueo, para que nadie reserve una cita mientras se desactiva
        Doctor doctor = doctorRepositorie.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        if (!activo && citaRepositorie.existsByDoctor_IdAndEstadoInAndFechaHoraFinAfter(
                id, List.of(EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA), clock.instant()))
            throw new ConflictException("El doctor tiene citas pendientes; reprogramelas o cancelelas primero");

        doctor.setActivo(activo);

        return modelMapper.map(doctorRepositorie.save(doctor), DoctorResponse.class);
    }

    @Override
    @Transactional
    public DoctorResponse modificarDoctor(UUID id, DoctorRequest doctorRequest) {

        Doctor doctor = doctorRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor no encontrado"));

        if (doctorRepositorie.existsByNumeroColegiaturaAndIdNot(doctorRequest.getNumeroColegiatura(), id))
            throw new ConflictException("El numero de colegiatura ya esta registrado");

        personaService.modificarPersona(doctor.getPersona().getId(), doctorRequest.getPersonaRequest());

        doctor.setNumeroColegiatura(doctorRequest.getNumeroColegiatura());
        doctor.setEspecialidad(doctorRequest.getEspecialidad());

        return modelMapper.map(doctorRepositorie.save(doctor), DoctorResponse.class);
    }

}
