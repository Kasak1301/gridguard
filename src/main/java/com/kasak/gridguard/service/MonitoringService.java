package com.kasak.gridguard.service;

import com.kasak.gridguard.dto.AlertResponse;
import com.kasak.gridguard.dto.MachineRequest;
import com.kasak.gridguard.dto.MachineResponse;
import com.kasak.gridguard.dto.ReadingRequest;
import com.kasak.gridguard.dto.ReadingResponse;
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

    private final UserRepository users;
    private final MachineRepository machines;
    private final ReadingRepository readings;
    private final AlertRepository alerts;
    private final AlertService alertService;

    public MonitoringService(UserRepository users, MachineRepository machines,
                             ReadingRepository readings, AlertRepository alerts,
                             AlertService alertService) {
        this.users = users;
        this.machines = machines;
        this.readings = readings;
        this.alerts = alerts;
        this.alertService = alertService;
    }

    public MachineResponse createMachine(long userId, MachineRequest req) {
        User owner = users.findById(userId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user, log in again"));
        Machine m = machines.save(new Machine(owner, req.name(), req.type(), req.location(), req.ratedCurrent()));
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
        alerts.saveAll(alertService.evaluate(machine, r));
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

    private MachineResponse toResponse(Machine m) {
        return new MachineResponse(m.getId(), m.getName(), m.getType(), m.getLocation(), m.getRatedCurrent());
    }

    private ReadingResponse toResponse(Reading r) {
        return new ReadingResponse(r.getId(), r.getRecordedAt(), r.getVibration(),
                r.getCurrent(), r.getTemperature());
    }
}