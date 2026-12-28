package com.resgistros.medicos.doctor.service;

import java.util.UUID;

import com.resgistros.medicos.doctor.dto.DoctorRequest;
import com.resgistros.medicos.doctor.dto.DoctorResponse;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface  DoctorService {

    DoctorResponse obtenerDoctor(UUID id);

    DoctorResponse guardarDoctor(DoctorRequest pacienteRequest);

    PaginationResult<DoctorResponse> listPaginated(PaginationRequest request);

    DoctorResponse modificarDoctor(UUID id, DoctorRequest pacienteRequest);

    DoctorResponse cambiarEstado(UUID id, boolean activo);
    
}
