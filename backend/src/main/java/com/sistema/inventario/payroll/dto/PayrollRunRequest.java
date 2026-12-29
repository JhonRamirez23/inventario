package com.sistema.inventario.payroll.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PayrollRunRequest(@NotNull LocalDate periodStart, @NotNull LocalDate periodEnd) {}
