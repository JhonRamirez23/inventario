package com.sistema.inventario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, AuthorizationIT.ProbeController.class})
class AuthorizationIT {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedRequestReturnsProblemDetail401() throws Exception {
        mockMvc.perform(get("/test/role-probe"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void authenticatedUserWithoutRequiredRoleReturnsProblemDetail403() throws Exception {
        mockMvc.perform(get("/test/role-probe").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(jwt -> jwt.claim("roles", java.util.List.of("NOMINA")))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void nominaCannotRegisterPurchase() throws Exception {
        mockMvc.perform(post("/api/purchases")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("nomina").roles("NOMINA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productId\":\"%s\",\"quantity\":1,\"unitPrice\":10.00}]}"
                                .formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @TestConfiguration(proxyBeanMethods = false)
    @RestController
    @RequestMapping("/test")
    static class ProbeController {
        @GetMapping("/role-probe")
        @PreAuthorize("hasRole('COMPRAS')")
        String probe() {
            return "ok";
        }
    }
}
