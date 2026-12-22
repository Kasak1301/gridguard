package com.kasak.gridguard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "readings", indexes = @Index(columnList = "machine_id, recorded_at"))
public class Reading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machine_id")
    private Machine machine;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(nullable = false)
    private double vibration;

    @Column(name = "current_amps", nullable = false)
    private double current;

    @Column(nullable = false)
    private double temperature;

    protected Reading() {}

    public Reading(Machine machine, Instant recordedAt, double vibration,
                   double current, double temperature) {
        this.machine = machine;
        this.recordedAt = recordedAt;
        this.vibration = vibration;
        this.current = current;
        this.temperature = temperature;
    }

    public Long getId() { return id; }
    public Machine getMachine() { return machine; }
    public Instant getRecordedAt() { return recordedAt; }
    public double getVibration() { return vibration; }
    public double getCurrent() { return current; }
    public double getTemperature() { return temperature; }
}
