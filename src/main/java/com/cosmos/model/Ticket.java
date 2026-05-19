package com.cosmos.model;

import java.math.BigDecimal;

public class Ticket {
    private int id;
    private int clientId;
    private int raceId;
    private Integer capsuleTypeId;
    private BigDecimal finalPrice;

    private Client client;
    private Race race;
    private CapsuleType capsuleType;

    public Ticket() {}

    public Ticket(int clientId, int raceId, Integer capsuleTypeId, BigDecimal finalPrice) {
        this.clientId = clientId;
        this.raceId = raceId;
        this.capsuleTypeId = capsuleTypeId;
        this.finalPrice = finalPrice;
    }

    public Ticket(int id, int clientId, int raceId, Integer capsuleTypeId, BigDecimal finalPrice) {
        this.id = id;
        this.clientId = clientId;
        this.raceId = raceId;
        this.capsuleTypeId = capsuleTypeId;
        this.finalPrice = finalPrice;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getRaceId() { return raceId; }
    public void setRaceId(int raceId) { this.raceId = raceId; }
    public Integer getCapsuleTypeId() { return capsuleTypeId; }
    public void setCapsuleTypeId(Integer capsuleTypeId) { this.capsuleTypeId = capsuleTypeId; }
    public BigDecimal getFinalPrice() { return finalPrice; }
    public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Race getRace() { return race; }
    public void setRace(Race race) { this.race = race; }
    public CapsuleType getCapsuleType() { return capsuleType; }
    public void setCapsuleType(CapsuleType capsuleType) { this.capsuleType = capsuleType; }

    @Override
    public String toString() {
        return String.format("Ticket{id=%d, clientId=%d, raceId=%d, capsuleTypeId=%d, finalPrice=%.2f}",
                id, clientId, raceId, capsuleTypeId, finalPrice);
    }
}