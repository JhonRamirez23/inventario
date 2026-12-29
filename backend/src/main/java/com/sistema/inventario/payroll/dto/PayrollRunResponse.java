package com.sistema.inventario.payroll.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PayrollRunResponse(UUID id, LocalDate periodStart, LocalDate periodEnd,
                                 String status, BigDecimal total, List<PayrollItemResponse> items) {
    public record PayrollItemResponse(UUID employeeId, String employeeName, BigDecimal grossAmount,
                                      BigDecimal deductions, BigDecimal netAmount) {}
}
