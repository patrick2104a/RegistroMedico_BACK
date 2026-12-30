package com.resgistros.medicos.consulta.service;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.consulta.dto.ConsultaResumen;
import com.resgistros.medicos.consulta.model.Consulta;
import com.resgistros.medicos.consulta.repositories.ConsultaRepositorie;
import com.resgistros.medicos.diagnostico.model.ConsultaDiagnostico;
import com.resgistros.medicos.diagnostico.repositories.DiagnosticoRepositorie;
import com.resgistros.medicos.doctor.model.Doctor;
import com.resgistros.medicos.paciente.repositories.PacienteRepositorie;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;
import com.resgistros.medicos.shared.pagination.PaginationResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistorialServiceImp implements HistorialService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ConsultaRepositorie consultaRepositorie;
    private final DiagnosticoRepositorie diagnosticoRepositorie;
    private final PacienteRepositorie pacienteRepositorie;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public PaginationResult<ConsultaResumen> listar(UUID pacienteId, Integer pageNumber, Integer pageSize) {

        if (!pacienteRepositorie.existsById(pacienteId))
            throw new ResourceNotFoundException("Paciente no encontrado");

        int numero = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int size = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, MAX_PAGE_SIZE);

        // De la más reciente a la más antigua
        Page<Consulta> page = consultaRepositorie.findByHistoriaClinica_Paciente_Id(pacienteId,
                PageRequest.of(numero - 1, size, Sort.by("fechaAtencion", "id").descending()));

        // Una sola búsqueda para los diagnósticos de toda la página, en vez de una por consulta
        List<UUID> ids = page.getContent().stream().map(Consulta::getId).toList();
        Map<UUID, ConsultaDiagnostico> principales = diagnosticoRepositorie
                .findByConsulta_IdInAndPrincipalTrue(ids)
                .stream()
                .collect(Collectors.toMap(d -> d.getConsulta().getId(), Function.identity()));

        PaginationResult<ConsultaResumen> response = new PaginationResult<>();
        response.setPageNumber(numero);
        response.setPageSize(size);
        response.setTotalNumberOfRecords(page.getTotalElements());
        response.setTotalNumberOfPages(page.getTotalPages());
        response.setData(page.getContent().stream()
                .map(consulta -> toResumen(consulta, principales.get(consulta.getId())))
                .toList());
        return response;
    }

    private ConsultaResumen toResumen(Consulta consulta, ConsultaDiagnostico principal) {

        Doctor doctor = consulta.getDoctor();

        ConsultaResumen resumen = new ConsultaResumen();
        resumen.setId(consulta.getId());
        resumen.setFechaAtencion(consulta.getFechaAtencion().atZone(clock.getZone()).toLocalDateTime());
        resumen.setEstado(consulta.getEstado());
        resumen.setDoctorId(doctor.getId());
        resumen.setDoctorNombre(doctor.getPersona().getNombres() + " " + doctor.getPersona().getApellidos());
        resumen.setEspecialidad(doctor.getEspecialidad());
        resumen.setMotivoConsulta(consulta.getMotivoConsulta());
        if (principal != null) {
            resumen.setDiagnosticoClave(principal.getCie10().getClave());
            resumen.setDiagnosticoDescripcion(principal.getCie10().getDescripcion());
        }
        return resumen;
    }

}
