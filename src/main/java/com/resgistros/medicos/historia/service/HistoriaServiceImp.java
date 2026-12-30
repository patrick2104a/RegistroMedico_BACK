package com.resgistros.medicos.historia.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.historia.dto.HistoriaRequest;
import com.resgistros.medicos.historia.dto.HistoriaResponse;
import com.resgistros.medicos.historia.model.HistoriaClinica;
import com.resgistros.medicos.historia.repositories.HistoriaRepositorie;
import com.resgistros.medicos.paciente.model.Paciente;
import com.resgistros.medicos.paciente.repositories.PacienteRepositorie;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistoriaServiceImp implements HistoriaService {

    private final HistoriaRepositorie historiaRepositorie;
    private final ModelMapper modelMapper;
    private final PacienteRepositorie pacienteRepositorie;
    private final Clock clock;

    @Override
    public HistoriaResponse obtenerHistoria(UUID id) {

        return historiaRepositorie.findById(id).map(p -> modelMapper.map(p, HistoriaResponse.class))
                .orElseThrow(() -> new ResourceNotFoundException("Historia no encontrado"));

    }

    @Override
    @Transactional
    public HistoriaResponse guardarHistoria(HistoriaRequest historiaRequest) {

        Paciente paciente = pacienteRepositorie.findById(historiaRequest.getPacienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        if (historiaRepositorie.existsByPaciente_Id(paciente.getId()))
            throw new ConflictException("El paciente ya tiene una historia clinica");

        LocalDate fechaApertura = historiaRequest.getFechaApertura() != null
                ? historiaRequest.getFechaApertura()
                : LocalDate.now(clock);

        HistoriaClinica save = crear(paciente, fechaApertura, historiaRequest.getObservaciones());

        return modelMapper.map(save, HistoriaResponse.class);

    }

    @Override
    @Transactional
    public HistoriaClinica obtenerOCrear(UUID pacienteId) {

        // El bloqueo evita que dos peticiones a la vez creen dos historias para el mismo paciente
        Paciente paciente = pacienteRepositorie.findWithLockById(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado"));

        return historiaRepositorie.findByPaciente_Id(pacienteId)
                .orElseGet(() -> crear(paciente, LocalDate.now(clock), null));
    }

    @Override
    public PaginationResult<HistoriaResponse> listPaginated(PaginationRequest request) {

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
        Page<HistoriaClinica> pageResult;

        if (request.getSearch() != null && !request.getSearch().isBlank()) {
            pageResult = historiaRepositorie
                    .findByCodigoHistoriaContainingIgnoreCase(request.getSearch().trim(), pageable);
        } else {
            pageResult = historiaRepositorie.findAll(pageable);
        }

        PaginationResult<HistoriaResponse> response = new PaginationResult<>();

        response.setPageNumber(pageNumber);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(pageResult.getTotalElements());
        response.setTotalNumberOfPages(pageResult.getTotalPages());
        response.setData(
                pageResult.getContent()
                        .stream()
                        .map(m -> modelMapper.map(m, HistoriaResponse.class))
                        .toList());

        return response;

    }

    private HistoriaClinica crear(Paciente paciente, LocalDate fechaApertura, String observaciones) {
        HistoriaClinica historiaClinica = new HistoriaClinica();
        historiaClinica.setPaciente(paciente);
        historiaClinica.setCodigoHistoria(generarCodigoHistoria());
        historiaClinica.setFechaApertura(fechaApertura);
        historiaClinica.setObservaciones(observaciones);
        return historiaRepositorie.save(historiaClinica);
    }

    private String generarCodigoHistoria() {
        return String.format("H%03d", historiaRepositorie.siguienteNumeroCodigo()); // H001, H002, ... H999, H1000
    }

}
