package com.sistema.inventario.payroll.repository;

import com.sistema.inventario.payroll.domain.Employee;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    List<Employee> findAllByActiveTrueOrderByLastNameAscFirstNameAsc();
    boolean existsByDocumentNumber(String documentNumber);
}
