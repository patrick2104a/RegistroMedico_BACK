package com.resgistros.medicos.paciente.controller;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.paciente.dto.PacienteRequest;
import com.resgistros.medicos.paciente.dto.PacienteResponse;
import com.resgistros.medicos.paciente.service.PacienteService;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping ("/api/v1/pacientes")
@RequiredArgsConstructor 
public class PacienteController {

    private final PacienteService pacienteService;

     @GetMapping
    public ResponseEntity<ResponseBase<PaginationResult<PacienteResponse>>> listaPaginada(
            @ParameterObject PaginationRequest request) {

        PaginationResult<PacienteResponse> page = pacienteService.listPaginated(request);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseBase.ok("Lista obtenida correctamente", page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<PacienteResponse>> getById(@PathVariable UUID id) {
        PacienteResponse response = pacienteService.obtenerPaciente(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseBase.ok("Paciente obtenida correctamente", response));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<PacienteResponse>> register(
            @Valid @RequestBody PacienteRequest request) {
        PacienteResponse response = pacienteService.guardarPaciente(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Paciente registrado correctamente", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<PacienteResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody PacienteRequest request) {

        PacienteResponse response = pacienteService.modificarPaciente(id, request);

        return ResponseEntity.ok(ResponseBase.ok("Paciente actualizado correctamente", response));
    }
    

}
