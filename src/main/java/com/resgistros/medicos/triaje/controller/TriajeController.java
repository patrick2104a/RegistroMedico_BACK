package com.resgistros.medicos.triaje.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.shared.response.ResponseBase;
import com.resgistros.medicos.triaje.dto.MedidasRequest;
import com.resgistros.medicos.triaje.dto.TriajeRequest;
import com.resgistros.medicos.triaje.dto.TriajeResponse;
import com.resgistros.medicos.triaje.service.TriajeService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/triajes")
@RequiredArgsConstructor
public class TriajeController {

    private final TriajeService triajeService;

    @PostMapping
    public ResponseEntity<ResponseBase<TriajeResponse>> register(@Valid @RequestBody TriajeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Triaje registrado correctamente", triajeService.registrar(request)));
    }

    @GetMapping("/cita/{citaId}")
    public ResponseEntity<ResponseBase<TriajeResponse>> getByCita(@PathVariable UUID citaId) {
        return ResponseEntity.ok(ResponseBase.ok("Triaje obtenido correctamente",
                triajeService.obtenerPorCita(citaId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<TriajeResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody MedidasRequest request) {
        return ResponseEntity.ok(ResponseBase.ok("Triaje actualizado correctamente",
                triajeService.modificar(id, request)));
    }

}
