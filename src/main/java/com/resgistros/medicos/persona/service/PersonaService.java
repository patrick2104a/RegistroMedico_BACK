package com.resgistros.medicos.persona.service;

import java.util.UUID;

import com.resgistros.medicos.persona.dto.PersonaRequest;
import com.resgistros.medicos.persona.dto.PersonaResponse;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface PersonaService {

    PersonaResponse obtenerPersona(UUID id);

    PersonaResponse guardarPersona(PersonaRequest pacienteRequest);

    PaginationResult<PersonaResponse> listPaginated(PaginationRequest request);

    PersonaResponse modificarPersona(UUID id, PersonaRequest pacienteRequest);

   

}
