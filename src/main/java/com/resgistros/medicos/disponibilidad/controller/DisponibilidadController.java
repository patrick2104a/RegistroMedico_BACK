package com.resgistros.medicos.disponibilidad.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.disponibilidad.dto.DisponibilidadRequest;
import com.resgistros.medicos.disponibilidad.dto.DisponibilidadResponse;
import com.resgistros.medicos.disponibilidad.service.DisponibilidadService;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/doctor/{doctorId}/disponibilidades")
@RequiredArgsConstructor
public class DisponibilidadController {

    private final DisponibilidadService disponibilidadService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<DisponibilidadResponse>>> listar(@PathVariable UUID doctorId) {
        return ResponseEntity.ok(ResponseBase.ok("Horario obtenido correctamente",
                disponibilidadService.listar(doctorId)));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<List<DisponibilidadResponse>>> register(
            @PathVariable UUID doctorId,
            @RequestBody @NotEmpty(message = "Debe enviar al menos un horario")
            List<@NotNull(message = "El horario no puede ser nulo") @Valid DisponibilidadRequest> requests) {
        List<DisponibilidadResponse> response = disponibilidadService.guardar(doctorId, requests);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Horarios registrados correctamente", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<DisponibilidadResponse>> update(
            @PathVariable UUID doctorId,
            @PathVariable UUID id,
            @Valid @RequestBody DisponibilidadRequest request) {
        DisponibilidadResponse response = disponibilidadService.modificar(doctorId, id, request);
        return ResponseEntity.ok(ResponseBase.ok("Horario actualizado correctamente", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseBase<Void>> desactivar(@PathVariable UUID doctorId, @PathVariable UUID id) {
        disponibilidadService.desactivar(doctorId, id);
        return ResponseEntity.ok(ResponseBase.ok("Horario eliminado correctamente", null));
    }

}
