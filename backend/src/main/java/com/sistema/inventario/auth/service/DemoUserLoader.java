package com.sistema.inventario.auth.service;

import com.sistema.inventario.auth.domain.User;
import com.sistema.inventario.auth.domain.UserRole;
import com.sistema.inventario.auth.repository.UserRepository;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("demo")
public class DemoUserLoader {
    @Bean
    CommandLineRunner loadDemoUsers(UserRepository users, PasswordEncoder passwordEncoder,
                                    @Value("${app.demo.password:Demo2026*}") String demoPassword) {
        return args -> {
            ensureUser(users, passwordEncoder, "superadmin", UserRole.SUPERADMIN, demoPassword);
            ensureUser(users, passwordEncoder, "compras", UserRole.COMPRAS, demoPassword);
            ensureUser(users, passwordEncoder, "nomina", UserRole.NOMINA, demoPassword);
        };
    }

    private void ensureUser(UserRepository users, PasswordEncoder passwordEncoder,
                            String username, UserRole role, String password) {
        if (!users.existsByUsername(username)) {
            users.save(new User(UUID.randomUUID(), username, passwordEncoder.encode(password), role, true));
        }
    }
}
