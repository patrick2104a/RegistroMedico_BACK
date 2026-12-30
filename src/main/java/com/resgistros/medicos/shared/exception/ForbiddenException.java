package com.resgistros.medicos.shared.exception;

/** 403: se sabe quién es, pero no tiene permiso. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

}
