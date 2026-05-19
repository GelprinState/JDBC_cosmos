package com.cosmos.model;

public class ShipCapsule {
    private int shipId;
    private int capsuleTypeId;
    private int quantity;

    public ShipCapsule() {}

    public ShipCapsule(int shipId, int capsuleTypeId, int quantity) {
        this.shipId = shipId;
        this.capsuleTypeId = capsuleTypeId;
        this.quantity = quantity;
    }

    public int getShipId() { return shipId; }
    public void setShipId(int shipId) { this.shipId = shipId; }
    public int getCapsuleTypeId() { return capsuleTypeId; }
    public void setCapsuleTypeId(int capsuleTypeId) { this.capsuleTypeId = capsuleTypeId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return String.format("ShipCapsule{shipId=%d, capsuleTypeId=%d, quantity=%d}", shipId, capsuleTypeId, quantity);
    }
}