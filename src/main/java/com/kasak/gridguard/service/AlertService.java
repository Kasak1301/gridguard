package com.kasak.gridguard.service;

import com.kasak.gridguard.model.Alert;
import com.kasak.gridguard.model.Machine;
import com.kasak.gridguard.model.Reading;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlertService {

    // Placeholder thresholds until the ML model replaces them
    static final double VIBRATION_WARN = 4.5;
    static final double VIBRATION_CRIT = 7.0;
    static final double TEMP_WARN = 75.0;
    static final double TEMP_CRIT = 90.0;

    public List<Alert> evaluate(Machine machine, Reading r) {
        List<Alert> result = new ArrayList<>();

        if (r.getVibration() >= VIBRATION_CRIT) {
            result.add(new Alert(machine, r, "CRITICAL",
                    String.format("Vibration %.2f mm/s is at or above %.1f", r.getVibration(), VIBRATION_CRIT)));
        } else if (r.getVibration() >= VIBRATION_WARN) {
            result.add(new Alert(machine, r, "WARNING",
                    String.format("Vibration %.2f mm/s is at or above %.1f", r.getVibration(), VIBRATION_WARN)));
        }

        if (r.getTemperature() >= TEMP_CRIT) {
            result.add(new Alert(machine, r, "CRITICAL",
                    String.format("Temperature %.1f C is at or above %.1f", r.getTemperature(), TEMP_CRIT)));
        } else if (r.getTemperature() >= TEMP_WARN) {
            result.add(new Alert(machine, r, "WARNING",
                    String.format("Temperature %.1f C is at or above %.1f", r.getTemperature(), TEMP_WARN)));
        }

        return result;
    }
}