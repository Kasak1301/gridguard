package com.kasak.gridguard.repository;

import com.kasak.gridguard.model.Reading;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingRepository extends JpaRepository<Reading, Long> {
    List<Reading> findByMachineIdAndRecordedAtBetweenOrderByRecordedAtAsc(
            Long machineId, Instant from, Instant to);
}