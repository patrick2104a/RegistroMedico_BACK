package com.resgistros.medicos.shared.exception;

/** 401: no se sabe quién es. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

}
