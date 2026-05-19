package com.cosmos.model;

import java.math.BigDecimal;

public class CapsuleType {
    private int id;
    private String capsuleClass;
    private BigDecimal price;

    public CapsuleType() {}

    public CapsuleType(String capsuleClass, BigDecimal price) {
        this.capsuleClass = capsuleClass;
        this.price = price;
    }

    public CapsuleType(int id, String capsuleClass, BigDecimal price) {
        this.id = id;
        this.capsuleClass = capsuleClass;
        this.price = price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCapsuleClass() { return capsuleClass; }
    public void setCapsuleClass(String capsuleClass) { this.capsuleClass = capsuleClass; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("CapsuleType{id=%d, class='%s', price=%.2f}", id, capsuleClass, price);
    }
}