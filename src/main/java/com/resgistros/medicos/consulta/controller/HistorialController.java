package com.resgistros.medicos.consulta.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.consulta.dto.ConsultaResumen;
import com.resgistros.medicos.consulta.service.HistorialService;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.shared.response.ResponseBase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/pacientes/{pacienteId}/consultas")
@RequiredArgsConstructor
public class HistorialController {

    private final HistorialService historialService;

    @GetMapping
    public ResponseEntity<ResponseBase<PaginationResult<ConsultaResumen>>> listar(
            @PathVariable UUID pacienteId,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) Integer pageSize) {
        return ResponseEntity.ok(ResponseBase.ok("Historial obtenido correctamente",
                historialService.listar(pacienteId, pageNumber, pageSize)));
    }

}
