package com.resgistros.medicos.doctor.controller;

import java.util.UUID;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.doctor.dto.CambiarActivoRequest;
import com.resgistros.medicos.doctor.dto.DoctorRequest;
import com.resgistros.medicos.doctor.dto.DoctorResponse;
import com.resgistros.medicos.doctor.service.DoctorService;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.shared.response.ResponseBase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<ResponseBase<PaginationResult<DoctorResponse>>> listaPaginada(
            @ParameterObject PaginationRequest request) {

        PaginationResult<DoctorResponse> page = doctorService.listPaginated(request);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseBase.ok("Lista obtenida correctamente", page));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseBase<DoctorResponse>> getById(@PathVariable UUID id) {
        DoctorResponse response = doctorService.obtenerDoctor(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ResponseBase.ok("Doctor obtenida correctamente", response));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<DoctorResponse>> register(
            @Valid @RequestBody DoctorRequest request) {
        DoctorResponse response = doctorService.guardarDoctor(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Doctor registrado correctamente", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<DoctorResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody DoctorRequest request) {

        DoctorResponse response = doctorService.modificarDoctor(id, request);

        return ResponseEntity.ok(ResponseBase.ok("Doctor actualizado correctamente", response));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseBase<DoctorResponse>> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody CambiarActivoRequest request) {

        DoctorResponse response = doctorService.cambiarEstado(id, request.getActivo());

        return ResponseEntity.ok(ResponseBase.ok(
                response.isActivo() ? "Doctor activado correctamente" : "Doctor desactivado correctamente", response));
    }

}
