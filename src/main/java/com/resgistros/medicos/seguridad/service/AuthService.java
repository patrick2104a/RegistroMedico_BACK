package com.resgistros.medicos.seguridad.service;

import com.resgistros.medicos.seguridad.dto.LoginRequest;
import com.resgistros.medicos.seguridad.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

}
