package com.resgistros.medicos.consulta.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.resgistros.medicos.consulta.model.Consulta;

import jakarta.persistence.LockModeType;

public interface ConsultaRepositorie extends JpaRepository<Consulta, UUID> {

    boolean existsByCita_Id(UUID citaId);

    Optional<Consulta> findByCita_Id(UUID citaId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Consulta> findWithLockById(UUID id);

}
