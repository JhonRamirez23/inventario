package com.sistema.inventario.payroll.repository;

import com.sistema.inventario.payroll.domain.PayrollRun;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, UUID> {}
