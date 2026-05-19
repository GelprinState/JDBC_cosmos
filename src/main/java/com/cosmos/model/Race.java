package com.cosmos.model;

public class Race {
    private int id;
    private int shipId;
    private String direction;
    private Ship ship;

    public Race() {}

    public Race(int shipId, String direction) {
        this.shipId = shipId;
        this.direction = direction;
    }

    public Race(int id, int shipId, String direction) {
        this.id = id;
        this.shipId = shipId;
        this.direction = direction;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getShipId() { return shipId; }
    public void setShipId(int shipId) { this.shipId = shipId; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public Ship getShip() { return ship; }
    public void setShip(Ship ship) { this.ship = ship; }

    @Override
    public String toString() {
        return String.format("Race{id=%d, shipId=%d, direction='%s'}", id, shipId, direction);
    }
}