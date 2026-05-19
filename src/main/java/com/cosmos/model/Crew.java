package com.cosmos.model;

import java.util.List;

public class Crew {
    private int id;
    private String crewName;
    private List<Worker> workers;
    private Ship ship;

    public Crew() {}

    public Crew(String crewName) {
        this.crewName = crewName;
    }

    public Crew(int id, String crewName) {
        this.id = id;
        this.crewName = crewName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCrewName() { return crewName; }
    public void setCrewName(String crewName) { this.crewName = crewName; }
    public List<Worker> getWorkers() { return workers; }
    public void setWorkers(List<Worker> workers) { this.workers = workers; }
    public Ship getShip() { return ship; }
    public void setShip(Ship ship) { this.ship = ship; }

    @Override
    public String toString() {
        return String.format("Crew{id=%d, name='%s'}", id, crewName);
    }
}