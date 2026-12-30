package com.resgistros.medicos.diagnostico.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.diagnostico.dto.DiagnosticoRequest;
import com.resgistros.medicos.diagnostico.dto.DiagnosticoResponse;
import com.resgistros.medicos.diagnostico.service.DiagnosticoService;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/consultas/{consultaId}/diagnosticos")
@RequiredArgsConstructor
public class DiagnosticoController {

    private final DiagnosticoService diagnosticoService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<DiagnosticoResponse>>> listar(@PathVariable UUID consultaId) {
        return ResponseEntity.ok(ResponseBase.ok("Lista obtenida correctamente",
                diagnosticoService.listar(consultaId)));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<DiagnosticoResponse>> agregar(
            @PathVariable UUID consultaId,
            @Valid @RequestBody DiagnosticoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Diagnostico agregado correctamente",
                        diagnosticoService.agregar(consultaId, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseBase<Void>> eliminar(@PathVariable UUID consultaId, @PathVariable UUID id) {
        diagnosticoService.eliminar(consultaId, id);
        return ResponseEntity.ok(ResponseBase.ok("Diagnostico eliminado correctamente", null));
    }

}
