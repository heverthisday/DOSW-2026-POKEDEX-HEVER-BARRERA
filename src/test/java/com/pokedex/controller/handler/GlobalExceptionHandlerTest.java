package com.pokedex.controller.handler;

import com.pokedex.controller.dto.response.ApiError;
import com.pokedex.core.exception.BusinessException;
import com.pokedex.core.exception.DuplicateResourceException;
import com.pokedex.core.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        when(request.getRequestURI()).thenReturn("/api/v1/pokemon/99");
    }

    @Test
    @DisplayName("ResourceNotFoundException mapea a 404 con errorCode NOT_FOUND")
    void handleNotFound_returns404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Pokemon", "id", 99L);

        ResponseEntity<ApiError> response = handler.handleNotFound(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().errorCode()).isEqualTo("NOT_FOUND");
    }

    @Test
    @DisplayName("DuplicateResourceException mapea a 409 con errorCode DUPLICATE")
    void handleDuplicate_returns409() {
        DuplicateResourceException ex = new DuplicateResourceException("Pokemon", "nationalNumber", 25);

        ResponseEntity<ApiError> response = handler.handleDuplicate(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody().errorCode()).isEqualTo("DUPLICATE");
    }

    @Test
    @DisplayName("AccessDeniedException mapea a 403 con errorCode FORBIDDEN")
    void handleAccessDenied_returns403() {
        AccessDeniedException ex = new AccessDeniedException("No autorizado");

        ResponseEntity<ApiError> response = handler.handleAccessDenied(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(403);
        assertThat(response.getBody().errorCode()).isEqualTo("FORBIDDEN");
    }

    @Test
    @DisplayName("BusinessException generica mapea a 400 con su propio errorCode")
    void handleBusiness_returns400() {
        BusinessException ex = new BusinessException("Equipo invalido", "TEAM_SIZE_EXCEEDED");

        ResponseEntity<ApiError> response = handler.handleBusiness(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().errorCode()).isEqualTo("TEAM_SIZE_EXCEEDED");
    }

    @Test
    @DisplayName("Exception generica mapea a 500 con errorCode INTERNAL_ERROR")
    void handleGeneric_returns500() {
        Exception ex = new RuntimeException("Algo exploto");

        ResponseEntity<ApiError> response = handler.handleGeneric(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().errorCode()).isEqualTo("INTERNAL_ERROR");
    }
}
