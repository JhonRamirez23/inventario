package com.sistema.inventario.auth.service;

import com.sistema.inventario.auth.domain.User;
import com.sistema.inventario.auth.domain.UserRole;
import com.sistema.inventario.auth.dto.UserCreateRequest;
import com.sistema.inventario.auth.dto.UserResponse;
import com.sistema.inventario.auth.repository.UserRepository;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserManagementService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (request.role() != UserRole.COMPRAS && request.role() != UserRole.NOMINA) {
            throw new IllegalArgumentException("El rol debe ser COMPRAS o NOMINA");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException(request.username());
        }

        User user = new User(UUID.randomUUID(), request.username(), passwordEncoder.encode(request.password()),
                request.role(), true);
        try {
            User saved = userRepository.saveAndFlush(user);
            return new UserResponse(saved.getId(), saved.getUsername(), saved.getRole());
        } catch (DataIntegrityViolationException exception) {
            throw new UserAlreadyExistsException(request.username());
        }
    }
}
