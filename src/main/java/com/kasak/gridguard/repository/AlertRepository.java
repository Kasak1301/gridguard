package com.kasak.gridguard.repository;

import com.kasak.gridguard.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByMachineIdOrderByCreatedAtDesc(long machineId);
}