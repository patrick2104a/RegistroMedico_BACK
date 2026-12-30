package com.resgistros.medicos.cie10.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.cie10.dto.Cie10Response;
import com.resgistros.medicos.cie10.service.Cie10Service;
import com.resgistros.medicos.shared.pagination.PaginationResult;
import com.resgistros.medicos.shared.response.ResponseBase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/cie10")
@RequiredArgsConstructor
public class Cie10Controller {

    private final Cie10Service cie10Service;

    @GetMapping
    public ResponseEntity<ResponseBase<PaginationResult<Cie10Response>>> buscar(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer pageNumber,
            @RequestParam(required = false) Integer pageSize) {
        return ResponseEntity.ok(ResponseBase.ok("Lista obtenida correctamente",
                cie10Service.buscar(search, pageNumber, pageSize)));
    }

}
