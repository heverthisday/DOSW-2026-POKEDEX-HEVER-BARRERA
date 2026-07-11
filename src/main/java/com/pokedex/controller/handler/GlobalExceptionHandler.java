package com.pokedex.controller.handler;

import com.pokedex.controller.dto.response.ApiError;
import com.pokedex.core.exception.DuplicateResourceException;
import com.pokedex.core.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.ResponseEntity.status;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req) {
        log.warn("Recurso no encontrado: {}", ex.getMessage());
        return status(404).body(buildError(404, ex.getErrorCode(), ex.getMessage(), req.getRequestURI(), List.of()));
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicate(DuplicateResourceException ex, HttpServletRequest req) {
        return status(409).body(buildError(409, ex.getErrorCode(), ex.getMessage(), req.getRequestURI(), List.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        return status(403).body(buildError(403, "FORBIDDEN", "No tienes permisos para esta operacion", req.getRequestURI(), List.of()));
    }

    @ExceptionHandler(com.pokedex.core.exception.BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(com.pokedex.core.exception.BusinessException ex, HttpServletRequest req) {
        log.warn("Regla de negocio violada [{}]: {}", ex.getErrorCode(), ex.getMessage());
        return status(400).body(buildError(400, ex.getErrorCode(), ex.getMessage(), req.getRequestURI(), List.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<ApiError.FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ApiError.FieldError(e.getField(), e.getDefaultMessage()))
                .toList();
        return status(400).body(buildError(400, "VALIDATION_ERROR",
                "Error de validacion en los datos de entrada", req.getRequestURI(), errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Error no controlado", ex);
        return status(500).body(buildError(500, "INTERNAL_ERROR",
                "Ocurrio un error inesperado", req.getRequestURI(), List.of()));
    }

    private ApiError buildError(int status, String code, String msg, String path, List<ApiError.FieldError> errors) {
        return new ApiError(status, code, msg, path, LocalDateTime.now(), errors);
    }
}
