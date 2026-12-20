package com.kasak.gridguard.repository;

import com.kasak.gridguard.model.Alert;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByMachineIdOrderByCreatedAtDesc(Long machineId);
}