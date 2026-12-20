package com.kasak.gridguard.repository;

import com.kasak.gridguard.model.Machine;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findByOwnerId(Long userId);
    Optional<Machine> findByIdAndOwnerId(Long id, Long ownerId);
}