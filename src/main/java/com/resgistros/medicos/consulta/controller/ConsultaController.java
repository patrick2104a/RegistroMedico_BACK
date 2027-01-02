package com.resgistros.medicos.consulta.controller;

import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.consulta.dto.ConsultaRequest;
import com.resgistros.medicos.consulta.dto.ConsultaResponse;
import com.resgistros.medicos.consulta.dto.IniciarConsultaRequest;
import com.resgistros.medicos.consulta.service.ConsultaPdfService;
import com.resgistros.medicos.consulta.service.ConsultaService;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/consultas")
@RequiredArgsConstructor
public class ConsultaController {

    private final ConsultaService consultaService;
    private final ConsultaPdfService consultaPdfService;

    @PostMapping
    public ResponseEntity<ResponseBase<ConsultaResponse>> iniciar(
            @Valid @RequestBody IniciarConsultaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Consulta iniciada correctamente", consultaService.iniciar(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<ConsultaResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseBase.ok("Consulta obtenida correctamente",
                consultaService.obtenerConsulta(id)));
    }

    @GetMapping("/cita/{citaId}")
    public ResponseEntity<ResponseBase<ConsultaResponse>> getByCita(@PathVariable UUID citaId) {
        return ResponseEntity.ok(ResponseBase.ok("Consulta obtenida correctamente",
                consultaService.obtenerPorCita(citaId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<ConsultaResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody ConsultaRequest request) {
        return ResponseEntity.ok(ResponseBase.ok("Consulta guardada correctamente",
                consultaService.modificar(id, request)));
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<ResponseBase<ConsultaResponse>> finalizar(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseBase.ok("Consulta finalizada correctamente",
                consultaService.finalizar(id)));
    }

    // Devuelve el archivo directamente, no un ResponseBase. Si falla, el error sí es un ResponseBase
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"consulta-" + id + ".pdf\"")
                .body(consultaPdfService.generar(id));
    }

}
