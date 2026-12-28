package com.resgistros.medicos.disponibilidad.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.disponibilidad.dto.ExcepcionRequest;
import com.resgistros.medicos.disponibilidad.dto.ExcepcionResponse;
import com.resgistros.medicos.disponibilidad.service.ExcepcionService;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/doctor/{doctorId}/excepciones")
@RequiredArgsConstructor
public class ExcepcionController {

    private final ExcepcionService excepcionService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<ExcepcionResponse>>> listar(
            @PathVariable UUID doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(ResponseBase.ok("Fechas obtenidas correctamente",
                excepcionService.listar(doctorId, desde, hasta)));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<List<ExcepcionResponse>>> register(
            @PathVariable UUID doctorId,
            @RequestBody @NotEmpty(message = "Debe enviar al menos una fecha")
            List<@NotNull(message = "La fecha no puede ser nula") @Valid ExcepcionRequest> requests) {
        List<ExcepcionResponse> response = excepcionService.guardar(doctorId, requests);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Fechas registradas correctamente", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<ExcepcionResponse>> update(
            @PathVariable UUID doctorId,
            @PathVariable UUID id,
            @Valid @RequestBody ExcepcionRequest request) {
        ExcepcionResponse response = excepcionService.modificar(doctorId, id, request);
        return ResponseEntity.ok(ResponseBase.ok("Fecha actualizada correctamente", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseBase<Void>> eliminar(@PathVariable UUID doctorId, @PathVariable UUID id) {
        excepcionService.eliminar(doctorId, id);
        return ResponseEntity.ok(ResponseBase.ok("Fecha eliminada correctamente", null));
    }

}
