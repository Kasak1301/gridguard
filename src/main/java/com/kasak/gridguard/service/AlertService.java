package com.kasak.gridguard.service;

import com.kasak.gridguard.model.Alert;
import com.kasak.gridguard.model.Machine;
import com.kasak.gridguard.model.Reading;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlertService {

    public List<Alert> evaluate(Machine machine, Reading reading) {
        List<Alert> alerts = new ArrayList<>();

        if (reading.getTemperature() > 90) {
            alerts.add(new Alert(machine, reading, "CRITICAL", "Temperature too high"));
        } else if (reading.getTemperature() > 75) {
            alerts.add(new Alert(machine, reading, "WARNING", "Temperature high"));
        }

        return alerts;
    }
}