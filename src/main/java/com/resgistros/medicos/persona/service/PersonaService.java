package com.resgistros.medicos.persona.service;

import java.util.UUID;

import com.resgistros.medicos.persona.dto.PersonaRequest;
import com.resgistros.medicos.persona.dto.PersonaResponse;
import com.resgistros.medicos.persona.model.Persona;
import com.resgistros.medicos.shared.pagination.PaginationRequest;
import com.resgistros.medicos.shared.pagination.PaginationResult;

public interface PersonaService {

    PersonaResponse obtenerPersona(UUID id);

    /**
     * Crea la persona o, si el documento ya existe, la reutiliza y actualiza con los datos
     * enviados; los que vienen vacíos se conservan. Si el nombre no coincide, lanza ConflictException.
     */
    Persona obtenerOCrearPersona(PersonaRequest personaRequest);

    PersonaResponse guardarPersona(PersonaRequest pacienteRequest);

    PaginationResult<PersonaResponse> listPaginated(PaginationRequest request);

    PersonaResponse modificarPersona(UUID id, PersonaRequest pacienteRequest);

   

}
