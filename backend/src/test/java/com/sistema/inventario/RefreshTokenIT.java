package com.sistema.inventario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.auth.domain.User;
import com.sistema.inventario.auth.domain.UserRole;
import com.sistema.inventario.auth.repository.UserRepository;
import com.sistema.inventario.auth.repository.RefreshTokenRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class RefreshTokenIT {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.save(new User(UUID.randomUUID(), "compras", passwordEncoder.encode("secreto"),
                UserRole.COMPRAS, true));
    }

    @Test
    void refreshRotatesAndReusingOldTokenRevokesFamily() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"compras\",\"password\":\"secreto\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String firstToken = login.getResponse().getCookie("refresh_token").getValue();

        MvcResult refresh = mockMvc.perform(post("/api/auth/refresh")
                        .cookie(login.getResponse().getCookie("refresh_token")))
                .andExpect(status().isOk())
                .andReturn();
        String secondToken = refresh.getResponse().getCookie("refresh_token").getValue();
        assertThat(secondToken).isNotEqualTo(firstToken);

        mockMvc.perform(post("/api/auth/refresh").cookie(login.getResponse().getCookie("refresh_token")))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/refresh")
                        .cookie(new jakarta.servlet.http.Cookie("refresh_token", secondToken)))
                .andExpect(status().isUnauthorized());
    }
}
