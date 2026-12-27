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
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PacienteServiceImp implements PacienteService {

    private final PacienteRepositorie pacienteRepositorie;
    private final ModelMapper modelMapper;

    @Override
    public PacienteResponse obtenerPaciente(UUID id) {
        return pacienteRepositorie.findById(id).map(p -> modelMapper.map(p, PacienteResponse.class))
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));
    }

    @Override
    @Transactional
    public PacienteResponse guardarPaciente(PacienteRequest pacienteRequest) {

        Persona persona = modelMapper.map(
                pacienteRequest.getPersonaRequest(),
                Persona.class);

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
                    .findByPersona_NombresContainingIgnoreCase(request.getSearch().trim(), pageable);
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
    public PacienteResponse modificarPaciente(UUID id, PacienteRequest pacienteRequest) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'modificarPaciente'");
    }

    private String generarCodigoPaciente() {
        Long total = pacienteRepositorie.count(); // o consulta del último correlativo
        long siguienteNumero = total + 1;
        return String.format("P%03d", siguienteNumero); // H001, H002, ... H999, H1000
    }

}
