package com.resgistros.medicos.diagnostico.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.resgistros.medicos.cie10.model.Cie10;
import com.resgistros.medicos.cie10.repositories.Cie10Repositorie;
import com.resgistros.medicos.consulta.model.Consulta;
import com.resgistros.medicos.consulta.repositories.ConsultaRepositorie;
import com.resgistros.medicos.consulta.service.ConsultaService;
import com.resgistros.medicos.diagnostico.dto.DiagnosticoRequest;
import com.resgistros.medicos.diagnostico.dto.DiagnosticoResponse;
import com.resgistros.medicos.diagnostico.model.ConsultaDiagnostico;
import com.resgistros.medicos.diagnostico.repositories.DiagnosticoRepositorie;
import com.resgistros.medicos.seguridad.service.UsuarioActual;
import com.resgistros.medicos.shared.exception.ConflictException;
import com.resgistros.medicos.shared.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiagnosticoServiceImp implements DiagnosticoService {

    private final DiagnosticoRepositorie diagnosticoRepositorie;
    private final Cie10Repositorie cie10Repositorie;
    private final ConsultaRepositorie consultaRepositorie;
    private final ConsultaService consultaService;
    private final UsuarioActual usuarioActual;

    @Override
    @Transactional(readOnly = true)
    public List<DiagnosticoResponse> listar(UUID consultaId) {

        if (!consultaRepositorie.existsById(consultaId))
            throw new ResourceNotFoundException("Consulta no encontrada");

        return diagnosticoRepositorie.findByConsulta_IdOrderByPrincipalDescCreadoEnAsc(consultaId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public DiagnosticoResponse agregar(UUID consultaId, DiagnosticoRequest request) {

        Consulta consulta = consultaService.bloquearEnCurso(consultaId);

        Cie10 cie10 = cie10Repositorie.findById(request.getCie10Id())
                .orElseThrow(() -> new ResourceNotFoundException("Codigo CIE-10 no encontrado"));

        if (diagnosticoRepositorie.existsByConsulta_IdAndCie10_Id(consultaId, cie10.getId()))
            throw new ConflictException("La consulta ya tiene el diagnostico " + cie10.getClave());

        if (request.getEsPrincipal() && diagnosticoRepositorie.existsByConsulta_IdAndPrincipalTrue(consultaId))
            throw new ConflictException("La consulta ya tiene un diagnostico principal");

        ConsultaDiagnostico diagnostico = new ConsultaDiagnostico();
        diagnostico.setConsulta(consulta);
        diagnostico.setCie10(cie10);
        diagnostico.setPrincipal(request.getEsPrincipal());
        diagnostico.setTipoDiagnostico(request.getTipoDiagnostico());
        diagnostico.setObservacion(request.getObservacion());

        consulta.setModificadoPor(usuarioActual.comoEntidad());

        return toResponse(diagnosticoRepositorie.save(diagnostico));
    }

    @Override
    @Transactional
    public void eliminar(UUID consultaId, UUID id) {

        Consulta consulta = consultaService.bloquearEnCurso(consultaId);

        ConsultaDiagnostico diagnostico = diagnosticoRepositorie.findByIdAndConsulta_Id(id, consultaId)
                .orElseThrow(() -> new ResourceNotFoundException("Diagnostico no encontrado"));

        diagnosticoRepositorie.delete(diagnostico);
        consulta.setModificadoPor(usuarioActual.comoEntidad());
    }

    private DiagnosticoResponse toResponse(ConsultaDiagnostico diagnostico) {
        DiagnosticoResponse response = new DiagnosticoResponse();
        response.setId(diagnostico.getId());
        response.setCie10Id(diagnostico.getCie10().getId());
        response.setClave(diagnostico.getCie10().getClave());
        response.setDescripcion(diagnostico.getCie10().getDescripcion());
        response.setEsPrincipal(diagnostico.isPrincipal());
        response.setTipoDiagnostico(diagnostico.getTipoDiagnostico());
        response.setObservacion(diagnostico.getObservacion());
        return response;
    }

}
