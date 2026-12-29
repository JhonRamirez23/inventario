package com.sistema.inventario.auth.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
