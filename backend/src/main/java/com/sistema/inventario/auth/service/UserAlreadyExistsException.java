package com.sistema.inventario.auth.service;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String username) {
        super("El usuario ya existe: " + username);
    }
}
