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
import static org.mockito.Mockito.when;

class AlertServiceTest {

    private final AlertService alertService = new AlertService();
    private final Machine machine = mock(Machine.class);

    private Reading reading(double vibration, double temperature) {
        return new Reading(machine, Instant.now(), vibration, 10.0, temperature);
    }

    private List<Alert> evaluateCurrent(double amps) {
        when(machine.getRatedCurrent()).thenReturn(10.0);
        return alertService.evaluate(machine, new Reading(machine, Instant.now(), 1.0, amps, 60.0));
    }

    @Test
    void normalReadingGivesNoAlerts() {
        assertTrue(alertService.evaluate(machine, reading(1.0, 60.0)).isEmpty());
    }

    @Test
    void vibrationJustBelowWarnGivesNoAlert() {
        assertTrue(alertService.evaluate(machine, reading(4.49, 60.0)).isEmpty());
    }

    @Test
    void vibrationExactlyAtWarnGivesWarning() {
        List<Alert> alerts = alertService.evaluate(machine, reading(4.5, 60.0));
        assertEquals(1, alerts.size());
        assertEquals("WARNING", alerts.get(0).getSeverity());
    }

    @Test
    void vibrationAtCriticalGivesCriticalOnly() {
        List<Alert> alerts = alertService.evaluate(machine, reading(7.0, 60.0));
        assertEquals(1, alerts.size());
        assertEquals("CRITICAL", alerts.get(0).getSeverity());
    }

    @Test
    void temperatureJustBelowWarnGivesNoAlert() {
        assertTrue(alertService.evaluate(machine, reading(1.0, 74.9)).isEmpty());
    }

    @Test
    void temperatureExactlyAtWarnGivesWarning() {
        List<Alert> alerts = alertService.evaluate(machine, reading(1.0, 75.0));
        assertEquals(1, alerts.size());
        assertEquals("WARNING", alerts.get(0).getSeverity());
    }

    @Test
    void temperatureAtCriticalGivesCriticalOnly() {
        List<Alert> alerts = alertService.evaluate(machine, reading(1.0, 90.0));
        assertEquals(1, alerts.size());
        assertEquals("CRITICAL", alerts.get(0).getSeverity());
    }

    @Test
    void criticalVibrationAndTemperatureGiveTwoCriticalAlerts() {
        List<Alert> alerts = alertService.evaluate(machine, reading(8.0, 95.0));
        assertEquals(2, alerts.size());
        assertTrue(alerts.stream().allMatch(a -> a.getSeverity().equals("CRITICAL")));
    }

    @Test
    void warningVibrationWithCriticalTemperatureGivesMixedAlerts() {
        List<Alert> alerts = alertService.evaluate(machine, reading(5.0, 95.0));
        assertEquals(2, alerts.size());
        assertEquals("WARNING", alerts.get(0).getSeverity());
        assertEquals("CRITICAL", alerts.get(1).getSeverity());
    }

    @Test
    void alertIsLinkedToMachineAndReading() {
        Reading r = reading(8.0, 60.0);
        Alert alert = alertService.evaluate(machine, r).get(0);
        assertEquals(machine, alert.getMachine());
        assertEquals(r, alert.getReading());
    }

    @Test
    void currentAt110PercentGivesNoAlert() {
        assertTrue(evaluateCurrent(11.0).isEmpty());
    }

    @Test
    void currentAbove110PercentGivesWarning() {
        assertEquals("WARNING", evaluateCurrent(11.5).get(0).getSeverity());
    }

    @Test
    void currentAbove125PercentGivesCritical() {
        assertEquals("CRITICAL", evaluateCurrent(13.0).get(0).getSeverity());
    }
}