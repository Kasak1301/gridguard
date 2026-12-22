package com.kasak.gridguard.service;

import com.kasak.gridguard.model.Alert;
import com.kasak.gridguard.model.Machine;
import com.kasak.gridguard.model.Reading;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class AlertServiceTest {

    private final AlertService alertService = new AlertService();
    private final Machine machine = mock(Machine.class);

    private Reading readingWithTemp(double temperature) {
        return new Reading(machine, Instant.now(), 1.0, 10.0, temperature);
    }

    @Test
    void normalTemperatureGivesNoAlert() {
        List<Alert> alerts = alertService.evaluate(machine, readingWithTemp(60));
        assertTrue(alerts.isEmpty());
    }

    @Test
    void temperatureAboveWarningGivesWarning() {
        List<Alert> alerts = alertService.evaluate(machine, readingWithTemp(80));
        assertEquals(1, alerts.size());
        assertEquals("WARNING", alerts.get(0).getSeverity());
    }

    @Test
    void temperatureAboveCriticalGivesCriticalOnly() {
        List<Alert> alerts = alertService.evaluate(machine, readingWithTemp(95));
        assertEquals(1, alerts.size());
        assertEquals("CRITICAL", alerts.get(0).getSeverity());
    }

    @Test
    void exactlyOnWarningThresholdGivesNoAlert() {
        assertTrue(alertService.evaluate(machine, readingWithTemp(75)).isEmpty());
    }

    @Test
    void exactlyOnCriticalThresholdGivesWarning() {
        List<Alert> alerts = alertService.evaluate(machine, readingWithTemp(90));
        assertEquals("WARNING", alerts.get(0).getSeverity());
    }

    @Test
    void alertIsLinkedToMachineAndReading() {
        Reading reading = readingWithTemp(95);
        Alert alert = alertService.evaluate(machine, reading).get(0);
        assertEquals(machine, alert.getMachine());
        assertEquals(reading, alert.getReading());
    }
}