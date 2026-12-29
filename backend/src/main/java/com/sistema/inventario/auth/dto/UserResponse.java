package com.sistema.inventario.auth.dto;

import com.sistema.inventario.auth.domain.UserRole;
import java.util.UUID;

public record UserResponse(UUID id, String username, UserRole role) {
}
