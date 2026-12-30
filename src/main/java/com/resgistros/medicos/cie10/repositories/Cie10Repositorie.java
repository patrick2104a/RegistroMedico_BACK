package com.resgistros.medicos.cie10.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.resgistros.medicos.cie10.model.Cie10;

public interface Cie10Repositorie extends JpaRepository<Cie10, Integer>, JpaSpecificationExecutor<Cie10> {

}
