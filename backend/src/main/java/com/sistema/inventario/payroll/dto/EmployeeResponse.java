package com.sistema.inventario.payroll.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record EmployeeResponse(UUID id, String documentNumber, String firstName,
                               String lastName, BigDecimal baseSalary, boolean active) {}
