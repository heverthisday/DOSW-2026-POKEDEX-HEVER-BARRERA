package com.pokedex.core.model;

/**
 * Roles del sistema.
 * GUEST no requiere token (acceso publico de solo lectura).
 * TRAINER: usuario autenticado estandar.
 * ADMIN: gestion completa del catalogo y usuarios.
 */
public enum Role {
    GUEST,
    TRAINER,
    ADMIN
}
