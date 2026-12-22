package com.kasak.gridguard.repository;

import com.kasak.gridguard.model.Reading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ReadingRepository extends JpaRepository<Reading, Long> {
    List<Reading> findByMachineIdAndRecordedAtBetweenOrderByRecordedAtAsc(
            long machineId, Instant from, Instant to);
}