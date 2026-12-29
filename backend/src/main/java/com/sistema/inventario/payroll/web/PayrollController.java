package com.sistema.inventario.payroll.web;

import com.sistema.inventario.payroll.dto.EmployeeCreateRequest;
import com.sistema.inventario.payroll.dto.EmployeeResponse;
import com.sistema.inventario.payroll.dto.PayrollRunRequest;
import com.sistema.inventario.payroll.dto.PayrollRunResponse;
import com.sistema.inventario.payroll.service.PayrollService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('SUPERADMIN', 'NOMINA')")
public class PayrollController {
    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/employees")
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeCreateRequest request) {
        EmployeeResponse response = payrollService.createEmployee(request);
        return ResponseEntity.created(URI.create("/api/employees/" + response.id())).body(response);
    }

    @GetMapping("/employees")
    public List<EmployeeResponse> employees() {
        return payrollService.activeEmployees();
    }

    @PostMapping("/payroll-runs")
    public ResponseEntity<PayrollRunResponse> liquidate(@Valid @RequestBody PayrollRunRequest request) {
        PayrollRunResponse response = payrollService.liquidate(request);
        return ResponseEntity.created(URI.create("/api/payroll-runs/" + response.id())).body(response);
    }
}
