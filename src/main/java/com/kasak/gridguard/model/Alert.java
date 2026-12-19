package com.kasak.gridguard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machine_id")
    private Machine machine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reading_id")
    private Reading reading;

    @Column(nullable = false)
    private String severity; // "WARNING" or "CRITICAL"

    @Column(nullable = false)
    private String message;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Alert() {}

    public Alert(Machine machine, Reading reading, String severity, String message) {
        this.machine = machine;
        this.reading = reading;
        this.severity = severity;
        this.message = message;
    }

    public Long getId() { return id; }
    public Machine getMachine() { return machine; }
    public Reading getReading() { return reading; }
    public String getSeverity() { return severity; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
}