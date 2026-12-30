package com.resgistros.medicos.consulta.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.resgistros.medicos.consulta.model.Consulta;

import jakarta.persistence.LockModeType;

public interface ConsultaRepositorie extends JpaRepository<Consulta, UUID> {

    boolean existsByCita_Id(UUID citaId);

    Optional<Consulta> findByCita_Id(UUID citaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Consulta> findWithLockById(UUID id);

    // Trae el doctor en la misma consulta en vez de uno por cada fila
    @EntityGraph(attributePaths = "doctor.persona")
    Page<Consulta> findByHistoriaClinica_Paciente_Id(UUID pacienteId, Pageable pageable);

}
