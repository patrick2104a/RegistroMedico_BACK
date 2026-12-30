package com.resgistros.medicos.diagnostico.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.diagnostico.model.ConsultaDiagnostico;

public interface DiagnosticoRepositorie extends JpaRepository<ConsultaDiagnostico, UUID> {

    boolean existsByConsulta_IdAndCie10_Id(UUID consultaId, Integer cie10Id);

    boolean existsByConsulta_IdAndPrincipalTrue(UUID consultaId);

    Optional<ConsultaDiagnostico> findByIdAndConsulta_Id(UUID id, UUID consultaId);

    // Primero el principal. Trae el cie10 en la misma consulta en vez de uno por uno
    @EntityGraph(attributePaths = "cie10")
    List<ConsultaDiagnostico> findByConsulta_IdOrderByPrincipalDescCreadoEnAsc(UUID consultaId);

    @EntityGraph(attributePaths = "cie10")
    List<ConsultaDiagnostico> findByConsulta_IdInAndPrincipalTrue(Collection<UUID> consultaIds);

}
