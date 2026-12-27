package com.resgistros.medicos.disponibilidad.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.disponibilidad.dto.TurnoResponse;
import com.resgistros.medicos.disponibilidad.service.TurnoService;
import com.resgistros.medicos.shared.response.ResponseBase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/doctor/{doctorId}/turnos")
@RequiredArgsConstructor
public class TurnoController {

    private final TurnoService turnoService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<TurnoResponse>>> listarLibres(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(ResponseBase.ok("Turnos obtenidos correctamente",
                turnoService.listarLibres(doctorId, fecha)));
    }

}
