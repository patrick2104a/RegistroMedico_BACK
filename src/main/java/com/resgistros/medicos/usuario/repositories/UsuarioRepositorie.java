package com.resgistros.medicos.usuario.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resgistros.medicos.usuario.model.Rol;
import com.resgistros.medicos.usuario.model.Usuario;

public interface UsuarioRepositorie extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    boolean existsByNombreUsuario(String nombreUsuario);

    boolean existsByRol(Rol rol);

    boolean existsByDoctor_Id(UUID doctorId);

    boolean existsByDoctor_IdAndIdNot(UUID doctorId, UUID id);

    List<Usuario> findAllByOrderByNombreCompletoAsc();

}
