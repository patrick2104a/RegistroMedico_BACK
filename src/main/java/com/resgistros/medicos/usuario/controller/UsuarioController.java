package com.resgistros.medicos.usuario.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.shared.response.ResponseBase;
import com.resgistros.medicos.usuario.dto.ClaveRequest;
import com.resgistros.medicos.usuario.dto.EstadoUsuarioRequest;
import com.resgistros.medicos.usuario.dto.UsuarioDatosRequest;
import com.resgistros.medicos.usuario.dto.UsuarioRequest;
import com.resgistros.medicos.usuario.dto.UsuarioResponse;
import com.resgistros.medicos.usuario.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/** Solo para el administrador. */
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<ResponseBase<List<UsuarioResponse>>> listar() {
        return ResponseEntity.ok(ResponseBase.ok("Lista obtenida correctamente", usuarioService.listar()));
    }

    @PostMapping
    public ResponseEntity<ResponseBase<UsuarioResponse>> register(@Valid @RequestBody UsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBase.ok("Usuario creado correctamente", usuarioService.crear(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseBase<UsuarioResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UsuarioDatosRequest request) {
        return ResponseEntity.ok(ResponseBase.ok("Usuario actualizado correctamente",
                usuarioService.modificar(id, request)));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ResponseBase<UsuarioResponse>> cambiarEstado(
            @PathVariable UUID id,
            @Valid @RequestBody EstadoUsuarioRequest request) {
        return ResponseEntity.ok(ResponseBase.ok(
                request.getActivo() ? "Usuario activado correctamente" : "Usuario desactivado correctamente",
                usuarioService.cambiarEstado(id, request.getActivo())));
    }

    @PatchMapping("/{id}/clave")
    public ResponseEntity<ResponseBase<Void>> restablecerClave(
            @PathVariable UUID id,
            @Valid @RequestBody ClaveRequest request) {
        usuarioService.restablecerClave(id, request.getClave());
        return ResponseEntity.ok(ResponseBase.ok("Clave cambiada correctamente", null));
    }

}
