package com.resgistros.medicos.shared.exception;

import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.resgistros.medicos.shared.response.ResponseBase;

import lombok.extern.slf4j.Slf4j;

@ControllerAdvice 
@Slf4j
public class GlobalExceptionHandler {

    // Código SQLSTATE de PostgreSQL para violación de una restricción UNIQUE
    private static final String SQLSTATE_VALOR_DUPLICADO = "23505";

    // Violación de una restricción EXCLUDE: dos citas a la misma hora
    private static final String SQLSTATE_HORARIO_OCUPADO = "23P01";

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
                .map(error -> error.isBindingFailure()
                        ? "El valor de '" + error.getField() + "' no es valido"
                        : error.getDefaultMessage())
                .toList();

        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error(errors));
    }

    // Validación de cuerpos que son listas: indica qué elemento falló, contando desde 1
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ResponseBase<Object>> handleListValidation(HandlerMethodValidationException ex) {

        if (ex.isForReturnValue())
            return handleGenericException(ex);

        List<String> errors = ex.getParameterValidationResults()
                .stream()
                .flatMap(result -> result.getResolvableErrors()
                        .stream()
                        .map(error -> result.getContainerIndex() == null
                                ? error.getDefaultMessage()
                                : "Elemento " + (result.getContainerIndex() + 1) + ": " + error.getDefaultMessage()))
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

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ResponseBase<Object>> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ResponseBase.error(ex.getMessage()));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ResponseBase<Object>> handleForbidden(ForbiddenException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ResponseBase.error(ex.getMessage()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseBase<Object>> handleBusiness(BusinessException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error(ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseBase<Object>> handleNotReadable(HttpMessageNotReadableException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error("El cuerpo de la solicitud falta o tiene un formato invalido"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseBase<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error("El valor de '" + ex.getName() + "' no es valido"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseBase<Object>> handleMissingParameter(MissingServletRequestParameterException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error("Falta el parametro '" + ex.getParameterName() + "'"));
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ResponseBase<Object>> handlePropertyReference(PropertyReferenceException ex) {
        return ResponseEntity
                .badRequest()
                .body(ResponseBase.error("No se puede ordenar por '" + ex.getPropertyName() + "'"));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ResponseBase<Object>> handleNoResource(NoResourceFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ResponseBase.error("La ruta solicitada no existe"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseBase<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(ex.getHeaders())
                .body(ResponseBase.error("El metodo " + ex.getMethod() + " no esta permitido en esta ruta"));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ResponseBase<Object>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ResponseBase.error("El contenido debe enviarse como application/json"));
    }

    // Los servicios ya comprueban los duplicados; esto cubre dos registros iguales simultáneos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseBase<Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        if (ex.getMostSpecificCause() instanceof SQLException sql
                && SQLSTATE_VALOR_DUPLICADO.equals(sql.getSQLState())) {
            log.warn("Registro duplicado: {}", sql.getMessage());
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ResponseBase.error("Ya existe un registro con esos datos"));
        }
        if (ex.getMostSpecificCause() instanceof SQLException sql
                && SQLSTATE_HORARIO_OCUPADO.equals(sql.getSQLState())) {
            log.warn("Horario ocupado: {}", sql.getMessage());
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(ResponseBase.error("Ya existe una cita en ese horario"));
        }
        return handleGenericException(ex);
    }

}
