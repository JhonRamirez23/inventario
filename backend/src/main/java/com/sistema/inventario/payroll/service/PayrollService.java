package com.sistema.inventario.payroll.service;

import com.sistema.inventario.payroll.domain.Employee;
import com.sistema.inventario.payroll.domain.PayrollItem;
import com.sistema.inventario.payroll.domain.PayrollRun;
import com.sistema.inventario.payroll.dto.EmployeeCreateRequest;
import com.sistema.inventario.payroll.dto.EmployeeResponse;
import com.sistema.inventario.payroll.dto.PayrollRunRequest;
import com.sistema.inventario.payroll.dto.PayrollRunResponse;
import com.sistema.inventario.payroll.repository.EmployeeRepository;
import com.sistema.inventario.payroll.repository.PayrollRunRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PayrollService {
    private final EmployeeRepository employeeRepository;
    private final PayrollRunRepository payrollRunRepository;
    private final Clock clock;

    public PayrollService(EmployeeRepository employeeRepository, PayrollRunRepository payrollRunRepository,
                          Clock clock) {
        this.employeeRepository = employeeRepository;
        this.payrollRunRepository = payrollRunRepository;
        this.clock = clock;
    }

    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        Employee employee = new Employee(UUID.randomUUID(), request.documentNumber().trim(),
                request.firstName().trim(), request.lastName().trim(), request.baseSalary(), clock.instant());
        return toResponse(employeeRepository.saveAndFlush(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> activeEmployees() {
        return employeeRepository.findAllByActiveTrueOrderByLastNameAscFirstNameAsc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public PayrollRunResponse liquidate(PayrollRunRequest request) {
        if (request.periodEnd().isBefore(request.periodStart())) {
            throw new IllegalArgumentException("El periodo final debe ser igual o posterior al periodo inicial");
        }
        List<Employee> employees = employeeRepository.findAllByActiveTrueOrderByLastNameAscFirstNameAsc();
        PayrollRun run = new PayrollRun(UUID.randomUUID(), request.periodStart(), request.periodEnd(), clock.instant());
        for (Employee employee : employees) {
            BigDecimal gross = employee.getBaseSalary();
            run.addItem(new PayrollItem(UUID.randomUUID(), employee, gross, BigDecimal.ZERO, gross));
        }
        return toResponse(payrollRunRepository.saveAndFlush(run));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getDocumentNumber(), employee.getFirstName(),
                employee.getLastName(), employee.getBaseSalary(), employee.isActive());
    }

    private PayrollRunResponse toResponse(PayrollRun run) {
        return new PayrollRunResponse(run.getId(), run.getPeriodStart(), run.getPeriodEnd(), run.getStatus(),
                run.getTotal(), run.getItems().stream().map(item -> new PayrollRunResponse.PayrollItemResponse(
                        item.getEmployee().getId(), item.getEmployee().getFirstName() + " " + item.getEmployee().getLastName(),
                        item.getGrossAmount(), item.getDeductions(), item.getNetAmount())).toList());
    }
}
