package com.resgistros.medicos.reporte.service;

import java.util.List;

import com.resgistros.medicos.reporte.dto.AtencionesDoctor;
import com.resgistros.medicos.reporte.dto.Conteo;
import com.resgistros.medicos.reporte.dto.DiagnosticoFrecuente;
import com.resgistros.medicos.reporte.dto.PacientesReporte;
import com.resgistros.medicos.reporte.dto.ReporteFiltro;

public interface ReporteService {

    PacientesReporte pacientes(ReporteFiltro filtro);

    List<Conteo> tiposDiagnostico(ReporteFiltro filtro);

    List<DiagnosticoFrecuente> diagnosticosFrecuentes(ReporteFiltro filtro);

    List<Conteo> citas(ReporteFiltro filtro);

    List<AtencionesDoctor> doctores(ReporteFiltro filtro);

}
