package com.sistema.inventario.payroll.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payroll_items")
public class PayrollItem {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payroll_run_id", nullable = false)
    private PayrollRun payrollRun;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "gross_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal grossAmount;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal deductions;

    @Column(name = "net_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal netAmount;

    protected PayrollItem() {}

    public PayrollItem(UUID id, Employee employee, BigDecimal grossAmount,
                       BigDecimal deductions, BigDecimal netAmount) {
        this.id = id;
        this.employee = employee;
        this.grossAmount = grossAmount;
        this.deductions = deductions;
        this.netAmount = netAmount;
    }

    void assignPayrollRun(PayrollRun payrollRun) { this.payrollRun = payrollRun; }

    public Employee getEmployee() { return employee; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public BigDecimal getDeductions() { return deductions; }
    public BigDecimal getNetAmount() { return netAmount; }
}
