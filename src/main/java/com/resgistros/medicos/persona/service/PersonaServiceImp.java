package com.resgistros.medicos.persona.service;

import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.resgistros.medicos.persona.dto.PersonaRequest;
import com.resgistros.medicos.persona.dto.PersonaResponse;
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.persona.repositories.PersonaRepositorie;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PersonaServiceImp implements PersonaService {

    private final PersonaRepositorie personaRepositorie;
    private final ModelMapper modelMapper;

    @Override
    public PersonaResponse obtenerPersona(UUID id) {

        return personaRepositorie.findById(id).map(p -> modelMapper.map(p, PersonaResponse.class))
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));
    }

    @Override
    public Persona obtenerOCrearPersona(PersonaRequest personaRequest) {

        return personaRepositorie.findByNumeroDocumento(personaRequest.getNumeroDocumento())
                .orElseGet(() -> personaRepositorie.save(modelMapper.map(personaRequest, Persona.class)));
    }

    @Override
    public PersonaResponse guardarPersona(PersonaRequest pacienteRequest) {

        boolean existe = personaRepositorie.existsByNumeroDocumento(pacienteRequest.getNumeroDocumento());

        if (existe)
            throw new ConflictException("El documento ya esta registrado");

        Persona paciente = new Persona();

        paciente.setNumeroDocumento(pacienteRequest.getNumeroDocumento());
        paciente.setNombres(pacienteRequest.getNombres());
        paciente.setApellidos(pacienteRequest.getApellidos());
        paciente.setSexo(pacienteRequest.getSexo());
        paciente.setFechaNacimiento(pacienteRequest.getFechaNacimiento());
        paciente.setTelefono(pacienteRequest.getTelefono());
        paciente.setCorreo(pacienteRequest.getCorreo());
        paciente.setDireccion(pacienteRequest.getDireccion());

        Persona save = personaRepositorie.save(paciente);

        return modelMapper.map(save, PersonaResponse.class);
    }

    @Override
    public PaginationResult<PersonaResponse> listPaginated(PaginationRequest request) {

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
        Page<Persona> pageResult;

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            pageResult = personaRepositorie
                    .findByNombresContainingIgnoreCase(request.getSearch().trim(), pageable);
        } else {
            pageResult = personaRepositorie.findAll(pageable);
        }

        PaginationResult<PersonaResponse> response = new PaginationResult<>();

        response.setPageNumber(pageNumber);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(pageResult.getTotalElements());
        response.setTotalNumberOfPages(pageResult.getTotalPages());
        response.setData(
                pageResult.getContent()
                        .stream()
                        .map(m -> modelMapper.map(m, PersonaResponse.class))
                        .toList());

        return response;
    }

    @Override
    public PersonaResponse modificarPersona(UUID id, PersonaRequest pacienteRequest) {

        Persona paciente = personaRepositorie.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Persona no encontrada"));

        if (personaRepositorie.existsByNumeroDocumentoAndIdNot(pacienteRequest.getNumeroDocumento(), id))
            throw new ConflictException("El documento ya esta registrado");

        paciente.setNumeroDocumento(pacienteRequest.getNumeroDocumento());
        paciente.setNombres(pacienteRequest.getNombres());
        paciente.setApellidos(pacienteRequest.getApellidos());
        paciente.setSexo(pacienteRequest.getSexo());
        paciente.setFechaNacimiento(pacienteRequest.getFechaNacimiento());
        paciente.setTelefono(pacienteRequest.getTelefono());
        paciente.setCorreo(pacienteRequest.getCorreo());
        paciente.setDireccion(pacienteRequest.getDireccion());

        Persona update = personaRepositorie.save(paciente);

        return modelMapper.map(update, PersonaResponse.class);

    }

    

}
