package com.kasak.gridguard.service;

import com.kasak.gridguard.dto.AlertResponse;
import com.kasak.gridguard.dto.MachineRequest;
import com.kasak.gridguard.dto.MachineResponse;
import com.kasak.gridguard.dto.ReadingRequest;
import com.kasak.gridguard.dto.ReadingResponse;
import com.kasak.gridguard.model.Alert;
import com.kasak.gridguard.model.Machine;
import com.kasak.gridguard.model.Reading;
import com.kasak.gridguard.model.User;
import com.kasak.gridguard.repository.AlertRepository;
import com.kasak.gridguard.repository.MachineRepository;
import com.kasak.gridguard.repository.ReadingRepository;
import com.kasak.gridguard.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class MonitoringService {

    // Placeholder thresholds until the ML model replaces them
    private static final double VIBRATION_WARN = 4.5;
    private static final double VIBRATION_CRIT = 7.0;
    private static final double TEMP_WARN = 75.0;
    private static final double TEMP_CRIT = 90.0;

    private final UserRepository users;
    private final MachineRepository machines;
    private final ReadingRepository readings;
    private final AlertRepository alerts;

    public MonitoringService(UserRepository users, MachineRepository machines,
                             ReadingRepository readings, AlertRepository alerts) {
        this.users = users;
        this.machines = machines;
        this.readings = readings;
        this.alerts = alerts;
    }

    public MachineResponse createMachine(long userId, MachineRequest req) {
        User owner = users.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user, log in again"));
        Machine m = machines.save(new Machine(owner, req.name(), req.type(), req.location()));
        return toResponse(m);
    }

    @Transactional(readOnly = true)
    public List<MachineResponse> listMachines(long userId) {
        return machines.findByOwnerId(userId).stream().map(this::toResponse).toList();
    }

    public ReadingResponse addReading(long userId, long machineId, ReadingRequest req) {
        Machine machine = ownedMachine(userId, machineId);
        Instant ts = req.recordedAt() != null ? req.recordedAt() : Instant.now();
        Reading r = readings.save(new Reading(machine, ts, req.vibration(), req.current(), req.temperature()));
        evaluate(machine, r);
        return toResponse(r);
    }

    @Transactional(readOnly = true)
    public List<ReadingResponse> listReadings(long userId, long machineId, Instant from, Instant to) {
        ownedMachine(userId, machineId);
        return readings.findByMachineIdAndRecordedAtBetweenOrderByRecordedAtAsc(machineId, from, to)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> listAlerts(long userId, long machineId) {
        ownedMachine(userId, machineId);
        return alerts.findByMachineIdOrderByCreatedAtDesc(machineId).stream()
                .map(a -> new AlertResponse(a.getId(), a.getReading().getId(),
                        a.getSeverity(), a.getMessage(), a.getCreatedAt()))
                .toList();
    }

    private Machine ownedMachine(long userId, long machineId) {
        return machines.findByIdAndOwnerId(machineId, userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Machine not found"));
    }

    private void evaluate(Machine machine, Reading r) {
        if (r.getVibration() >= VIBRATION_CRIT) {
            raise(machine, r, "CRITICAL",
                    String.format("Vibration %.2f mm/s is at or above %.1f", r.getVibration(), VIBRATION_CRIT));
        } else if (r.getVibration() >= VIBRATION_WARN) {
            raise(machine, r, "WARNING",
                    String.format("Vibration %.2f mm/s is at or above %.1f", r.getVibration(), VIBRATION_WARN));
        }
        if (r.getTemperature() >= TEMP_CRIT) {
            raise(machine, r, "CRITICAL",
                    String.format("Temperature %.1f C is at or above %.1f", r.getTemperature(), TEMP_CRIT));
        } else if (r.getTemperature() >= TEMP_WARN) {
            raise(machine, r, "WARNING",
                    String.format("Temperature %.1f C is at or above %.1f", r.getTemperature(), TEMP_WARN));
        }
    }

    private void raise(Machine machine, Reading r, String severity, String message) {
        alerts.save(new Alert(machine, r, severity, message));
    }

    private MachineResponse toResponse(Machine m) {
        return new MachineResponse(m.getId(), m.getName(), m.getType(), m.getLocation());
    }

    private ReadingResponse toResponse(Reading r) {
        return new ReadingResponse(r.getId(), r.getRecordedAt(), r.getVibration(),
                r.getCurrent(), r.getTemperature());
    }
}