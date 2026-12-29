package com.resgistros.medicos.paciente.service;

import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.paciente.dto.PacienteRequest;
import com.resgistros.medicos.paciente.dto.PacienteResponse;
import com.resgistros.medicos.paciente.model.Paciente;
import com.resgistros.medicos.paciente.repositories.PacienteRepositorie;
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
public class PacienteServiceImp implements PacienteService {

    private final PacienteRepositorie pacienteRepositorie;
    private final PersonaService personaService;
    private final ModelMapper modelMapper;

    @Override
    public PacienteResponse obtenerPaciente(UUID id) {
        return pacienteRepositorie.findById(id).map(p -> modelMapper.map(p, PacienteResponse.class))
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));
    }

    @Override
    @Transactional
    public PacienteResponse guardarPaciente(PacienteRequest pacienteRequest) {

        Persona persona = personaService.obtenerOCrearPersona(pacienteRequest.getPersonaRequest());

        if (pacienteRepositorie.existsByPersona_Id(persona.getId()))
            throw new ConflictException("El paciente ya esta registrado");

        Paciente paciente = new Paciente();
        paciente.setPersona(persona);
        paciente.setCodigoPaciente(generarCodigoPaciente());

        Paciente guardado = pacienteRepositorie.save(paciente);

        return modelMapper.map(guardado, PacienteResponse.class);
    }

    @Override
    public PaginationResult<PacienteResponse> listPaginated(PaginationRequest request) {
        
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
        Page<Paciente> pageResult;

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            pageResult = pacienteRepositorie
                    .findAll(BusquedaPersona.contiene(request.getSearch()), pageable);
        } else {
            pageResult = pacienteRepositorie.findAll(pageable);
        }

        PaginationResult<PacienteResponse> response = new PaginationResult<>();

        response.setPageNumber(pageNumber);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(pageResult.getTotalElements());
        response.setTotalNumberOfPages(pageResult.getTotalPages());
        response.setData(
                pageResult.getContent()
                        .stream()
                        .map(m -> modelMapper.map(m, PacienteResponse.class))
                        .toList());

        return response;
    }

    @Override
    @Transactional
    public PacienteResponse modificarPaciente(UUID id, PacienteRequest pacienteRequest) {

        Paciente paciente = pacienteRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        personaService.modificarPersona(paciente.getPersona().getId(), pacienteRequest.getPersonaRequest());

        return modelMapper.map(paciente, PacienteResponse.class);
    }

    private String generarCodigoPaciente() {
        return String.format("P%03d", pacienteRepositorie.siguienteNumeroCodigo()); // P001, P002, ... P999, P1000
    }

}
