package com.cosmos.model;

import java.math.BigDecimal;

public class Luggage {
    private int id;
    private BigDecimal mass;
    private String food;
    private Integer clientId;
    private Client client;

    public Luggage() {}

    public Luggage(BigDecimal mass, String food) {
        this.mass = mass;
        this.food = food;
    }

    public Luggage(int id, BigDecimal mass, String food, Integer clientId) {
        this.id = id;
        this.mass = mass;
        this.food = food;
        this.clientId = clientId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public BigDecimal getMass() { return mass; }
    public void setMass(BigDecimal mass) { this.mass = mass; }
    public String getFood() { return food; }
    public void setFood(String food) { this.food = food; }
    public Integer getClientId() { return clientId; }
    public void setClientId(Integer clientId) { this.clientId = clientId; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    @Override
    public String toString() {
        return String.format("Luggage{id=%d, mass=%s, food='%s', clientId=%d}", id, mass, food, clientId);
    }
}