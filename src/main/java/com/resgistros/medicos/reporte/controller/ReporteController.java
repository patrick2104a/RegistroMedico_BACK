package com.resgistros.medicos.reporte.controller;

import java.util.List;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.reporte.dto.AtencionesDoctor;
import com.resgistros.medicos.reporte.dto.Conteo;
import com.resgistros.medicos.reporte.dto.DiagnosticoFrecuente;
import com.resgistros.medicos.reporte.dto.PacientesReporte;
import com.resgistros.medicos.reporte.dto.ReporteFiltro;
import com.resgistros.medicos.reporte.service.ReporteService;
import com.resgistros.medicos.shared.response.ResponseBase;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private static final String MENSAJE = "Reporte obtenido correctamente";

    private final ReporteService reporteService;

    @GetMapping("/pacientes")
    public ResponseEntity<ResponseBase<PacientesReporte>> pacientes(@ParameterObject ReporteFiltro filtro) {
        return ResponseEntity.ok(ResponseBase.ok(MENSAJE, reporteService.pacientes(filtro)));
    }

    @GetMapping("/tipos-diagnostico")
    public ResponseEntity<ResponseBase<List<Conteo>>> tiposDiagnostico(@ParameterObject ReporteFiltro filtro) {
        return ResponseEntity.ok(ResponseBase.ok(MENSAJE, reporteService.tiposDiagnostico(filtro)));
    }

    @GetMapping("/diagnosticos-frecuentes")
    public ResponseEntity<ResponseBase<List<DiagnosticoFrecuente>>> diagnosticosFrecuentes(
            @ParameterObject ReporteFiltro filtro) {
        return ResponseEntity.ok(ResponseBase.ok(MENSAJE, reporteService.diagnosticosFrecuentes(filtro)));
    }

    @GetMapping("/citas")
    public ResponseEntity<ResponseBase<List<Conteo>>> citas(@ParameterObject ReporteFiltro filtro) {
        return ResponseEntity.ok(ResponseBase.ok(MENSAJE, reporteService.citas(filtro)));
    }

    @GetMapping("/doctores")
    public ResponseEntity<ResponseBase<List<AtencionesDoctor>>> doctores(@ParameterObject ReporteFiltro filtro) {
        return ResponseEntity.ok(ResponseBase.ok(MENSAJE, reporteService.doctores(filtro)));
    }

}
