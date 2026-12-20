package com.kasak.gridguard.controller;

import com.kasak.gridguard.dto.AlertResponse;
import com.kasak.gridguard.dto.MachineRequest;
import com.kasak.gridguard.dto.MachineResponse;
import com.kasak.gridguard.dto.ReadingRequest;
import com.kasak.gridguard.dto.ReadingResponse;
import com.kasak.gridguard.service.MonitoringService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/machines")
public class MachineController {

    private final MonitoringService service;

    public MachineController(MonitoringService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MachineResponse create(@AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody MachineRequest req) {
        return service.createMachine(userId(jwt), req);
    }

    @GetMapping
    public List<MachineResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.listMachines(userId(jwt));
    }

    @PostMapping("/{id}/readings")
    @ResponseStatus(HttpStatus.CREATED)
    public ReadingResponse addReading(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                      @Valid @RequestBody ReadingRequest req) {
        return service.addReading(userId(jwt), id, req);
    }

    @GetMapping("/{id}/readings")
    public List<ReadingResponse> readings(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
                                          @RequestParam(required = false) Instant from,
                                          @RequestParam(required = false) Instant to) {
        return service.listReadings(userId(jwt), id,
                from != null ? from : Instant.EPOCH,
                to != null ? to : Instant.now().plusSeconds(60));
    }

    @GetMapping("/{id}/alerts")
    public List<AlertResponse> alerts(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        return service.listAlerts(userId(jwt), id);
    }

    private static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}