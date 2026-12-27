package com.resgistros.medicos.historia.controller;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.historia.dto.HistoriaRequest;
import com.resgistros.medicos.historia.dto.HistoriaResponse;
import com.resgistros.medicos.historia.service.HistoriaService;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/historias")
@RequiredArgsConstructor
public class HistoriaController {

    private final HistoriaService historiaService;

    @GetMapping
    public ResponseEntity<ResponseBase<PaginationResult<HistoriaResponse>>> listaPaginada(
            @ParameterObject PaginationRequest request) {

        PaginationResult<HistoriaResponse> page = historiaService.listPaginated(request);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseBase.ok("Lista obtenida correctamente", page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<HistoriaResponse>> getById(@PathVariable UUID id) {
        HistoriaResponse response = historiaService.obtenerHistoria(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseBase.ok("Historia obtenida correctamente", response));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<HistoriaResponse>> register(
            @Valid @RequestBody HistoriaRequest request) {
        HistoriaResponse response = historiaService.guardarHistoria(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Historia registrado correctamente", response));
    }

   

}
