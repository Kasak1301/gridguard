package com.kasak.gridguard.model;

import jakarta.persistence.*;

@Entity
@Table(name = "machines")
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User owner;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type; // "motor" or "transformer"

    private String location;

    @Column(name = "rated_current")
    private Double ratedCurrent; // amps, optional

    protected Machine() {}

    public Machine(User owner, String name, String type, String location, Double ratedCurrent) {
        this.owner = owner;
        this.name = name;
        this.type = type;
        this.location = location;
        this.ratedCurrent = ratedCurrent;
    }

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getLocation() { return location; }
    public Double getRatedCurrent() { return ratedCurrent; }
}