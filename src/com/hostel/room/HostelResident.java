package com.hostel.room;

public class HostelResident extends HostelMember {
    protected double messFee;

    public HostelResident(String name, double roomRent, double messFee) {
        super(name, roomRent);
        this.messFee = messFee;
    }

    @Override
    public double calculateMonthlyDue() { return roomRent + messFee; }
}
