package com.cosmos.model;

import java.util.List;

public class Ship {
    private int id;
    private String name;
    private String typeShip;
    private int crewId;
    private Crew crew;
    private List<ShipCapsule> capsules;

    public Ship() {}

    public Ship(String name, String typeShip, int crewId) {
        this.name = name;
        this.typeShip = typeShip;
        this.crewId = crewId;
    }

    public Ship(int id, String name, String typeShip, int crewId) {
        this.id = id;
        this.name = name;
        this.typeShip = typeShip;
        this.crewId = crewId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTypeShip() { return typeShip; }
    public void setTypeShip(String typeShip) { this.typeShip = typeShip; }
    public int getCrewId() { return crewId; }
    public void setCrewId(int crewId) { this.crewId = crewId; }
    public Crew getCrew() { return crew; }
    public void setCrew(Crew crew) { this.crew = crew; }
    public List<ShipCapsule> getCapsules() { return capsules; }
    public void setCapsules(List<ShipCapsule> capsules) { this.capsules = capsules; }

    @Override
    public String toString() {
        return String.format("Ship{id=%d, name='%s', type='%s', crewId=%d}", id, name, typeShip, crewId);
    }
}