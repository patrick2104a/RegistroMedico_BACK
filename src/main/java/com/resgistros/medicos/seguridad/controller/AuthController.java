package com.resgistros.medicos.seguridad.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.resgistros.medicos.seguridad.dto.CambiarMiClaveRequest;
import com.resgistros.medicos.seguridad.dto.LoginRequest;
import com.resgistros.medicos.seguridad.dto.LoginResponse;
import com.resgistros.medicos.seguridad.service.AuthService;
import com.resgistros.medicos.shared.response.ResponseBase;
import com.resgistros.medicos.usuario.dto.UsuarioResponse;
import com.resgistros.medicos.usuario.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<ResponseBase<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ResponseBase.ok("Sesion iniciada correctamente", authService.login(request)));
    }

    @GetMapping("/yo")
    public ResponseEntity<ResponseBase<UsuarioResponse>> yo() {
        return ResponseEntity.ok(ResponseBase.ok("Usuario obtenido correctamente", usuarioService.obtenerMisDatos()));
    }

    @PatchMapping("/clave")
    public ResponseEntity<ResponseBase<Void>> cambiarMiClave(@Valid @RequestBody CambiarMiClaveRequest request) {
        usuarioService.cambiarMiClave(request.getClaveActual(), request.getClaveNueva());
        return ResponseEntity.ok(ResponseBase.ok("Clave cambiada correctamente. Inicie sesion otra vez", null));
    }

}
