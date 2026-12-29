package com.sistema.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sistema.inventario.payroll.repository.EmployeeRepository;
import com.sistema.inventario.payroll.repository.PayrollRunRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PayrollIT {
    @Autowired private MockMvc mockMvc;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private PayrollRunRepository payrollRunRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        payrollRunRepository.deleteAll();
        employeeRepository.deleteAll();
    }

    @Test
    void nominaUserCreatesEmployeeAndLiquidatesPeriod() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("nomina").roles("NOMINA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"documentNumber":"CC-100","firstName":"Ana","lastName":"Pérez","baseSalary":2500000.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/employees")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("nomina").roles("NOMINA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].documentNumber").value("CC-100"));

        mockMvc.perform(post("/api/payroll-runs")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("nomina").roles("NOMINA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"periodStart":"2026-01-01","periodEnd":"2026-01-31"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.total").value(2500000.00))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].grossAmount").value(2500000.00))
                .andExpect(jsonPath("$.items[0].deductions").value(0.00))
                .andExpect(jsonPath("$.items[0].netAmount").value(2500000.00));

        assertEquals(1, payrollRunRepository.count());
        var run = payrollRunRepository.findAll().getFirst();
        assertNotNull(run.getId());
        assertEquals(new BigDecimal("2500000.00"), run.getTotal());
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from payroll_items where payroll_run_id = ?", Long.class, run.getId()));
    }

    @Test
    void comprasUserCannotAccessPayroll() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("compras").roles("COMPRAS")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void invalidPeriodIsRejected() throws Exception {
        mockMvc.perform(post("/api/payroll-runs")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("nomina").roles("NOMINA"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"periodStart":"2026-02-01","periodEnd":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
