package com.cosmos.model;

import java.util.List;

public class Worker {
    private int id;
    private String firstName;
    private String lastName;
    private String phone;
    private String rank;
    private List<Crew> crews;

    public Worker() {}

    public Worker(String firstName, String lastName, String phone, String rank) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.rank = rank;
    }

    public Worker(int id, String firstName, String lastName, String phone, String rank) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.rank = rank;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }
    public List<Crew> getCrews() { return crews; }
    public void setCrews(List<Crew> crews) { this.crews = crews; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.format("Worker{id=%d, name='%s %s', phone='%s', rank='%s'}",
                id, firstName, lastName, phone, rank);
    }
}