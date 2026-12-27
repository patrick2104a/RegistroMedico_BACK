package com.resgistros.medicos.cita.controller;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.cita.dto.CambiarEstadoRequest;
import com.resgistros.medicos.cita.dto.CitaFiltro;
import com.resgistros.medicos.cita.dto.CitaRequest;
import com.resgistros.medicos.cita.dto.CitaResponse;
import com.resgistros.medicos.cita.dto.ReprogramarRequest;
import com.resgistros.medicos.cita.service.CitaService;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/citas")
@RequiredArgsConstructor
public class CitaController {

    private final CitaService citaService;

    @GetMapping
    public ResponseEntity<ResponseBase<PaginationResult<CitaResponse>>> listaPaginada(
            @ParameterObject CitaFiltro filtro) {
        return ResponseEntity.ok(ResponseBase.ok("Lista obtenida correctamente", citaService.listPaginated(filtro)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<CitaResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseBase.ok("Cita obtenida correctamente", citaService.obtenerCita(id)));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<CitaResponse>> register(@Valid @RequestBody CitaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Cita reservada correctamente", citaService.reservar(request)));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseBase<CitaResponse>> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody CambiarEstadoRequest request) {
        return ResponseEntity.ok(ResponseBase.ok("Estado actualizado correctamente",
                citaService.cambiarEstado(id, request.getEstado())));
    }

    @PatchMapping("/{id}/reprogramar")
    public ResponseEntity<ResponseBase<CitaResponse>> reprogramar(
            @PathVariable UUID id,
            @Valid @RequestBody ReprogramarRequest request) {
        return ResponseEntity.ok(ResponseBase.ok("Cita reprogramada correctamente",
                citaService.reprogramar(id, request)));
    }

}
