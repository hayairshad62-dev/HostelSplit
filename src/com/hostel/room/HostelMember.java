package com.hostel.room;

public class HostelMember {
    protected String name;
    protected double roomRent;

    public HostelMember(String name, double roomRent) {
        this.name = name;
        this.roomRent = roomRent;
    }

    public double calculateMonthlyDue() { return roomRent; }
    public String getName() { return name; }
}
