package com.resgistros.medicos.shared.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.resgistros.medicos.shared.response.ResponseBase;

import lombok.extern.slf4j.Slf4j;

@ControllerAdvice 
@Slf4j
public class GlobalExceptionHandler {

     @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseBase<Object>> handleGenericException(Exception ex) {
        // antes se devolvía el 500 sin dejar rastro en el log — cualquier error no controlado
        // en toda la app quedaba invisible en consola, imposible de diagnosticar sin esto
        log.error("Error no controlado", ex);

        ResponseBase<Object> response = ResponseBase.error("Error interno del servidor");

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

   
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseBase<Object>> handleValidation(MethodArgumentNotValidException ex) {

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .toList();

        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error(errors));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseBase<Object>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ResponseBase.error(ex.getMessage()));
    }


    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ResponseBase<Object>> handleConflict(ConflictException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ResponseBase.error(ex.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseBase<Object>> handleBusiness(BusinessException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error(ex.getMessage()));
    }


    
}
