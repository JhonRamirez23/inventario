package com.sistema.inventario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.auth.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"spring.profiles.active=demo", "app.demo.password=Demo2026*"})
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UserManagementIT {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;

    @Test
    void superadminCreatesUserWithoutReturningPasswordAndCreatedUserCanLogin() throws Exception {
        String username = "usuario-" + UUID.randomUUID();
        mockMvc.perform(post("/api/users")
                        .with(user("superadmin").roles("SUPERADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"clave-segura-123\",\"role\":\"COMPRAS\"}"
                                .formatted(username)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.role").value("COMPRAS"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        var created = userRepository.findByUsername(username).orElseThrow();
        assertThat(created.getPasswordHash()).startsWith("$2");
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"clave-segura-123\"}".formatted(username)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void comprasAndNominaCannotCreateUsers() throws Exception {
        for (String role : List.of("COMPRAS", "NOMINA")) {
            mockMvc.perform(post("/api/users")
                            .with(user("usuario").roles(role))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"bloqueado\",\"password\":\"clave-segura-123\",\"role\":\"NOMINA\"}"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.errors").isArray());
        }
    }

    @Test
    void duplicateUsernameReturns409AndSuperadminRoleIsRejected() throws Exception {
        String username = "duplicado-" + UUID.randomUUID();
        String request = "{\"username\":\"%s\",\"password\":\"clave-segura-123\",\"role\":\"NOMINA\"}"
                .formatted(username);
        var superadmin = user("superadmin").roles("SUPERADMIN");
        mockMvc.perform(post("/api/users").with(superadmin).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/users").with(user("superadmin").roles("SUPERADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/users").with(user("superadmin").roles("SUPERADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"otro-usuario\",\"password\":\"clave-segura-123\",\"role\":\"SUPERADMIN\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void demoUsersCanAllLogin() throws Exception {
        for (String username : List.of("superadmin", "compras", "nomina")) {
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"%s\",\"password\":\"Demo2026*\"}".formatted(username)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").isNotEmpty());
        }
    }
}
