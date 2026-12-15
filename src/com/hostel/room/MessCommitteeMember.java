package com.hostel.room;

public class MessCommitteeMember extends HostelResident {
    private double discount;

    public MessCommitteeMember(String name, double roomRent,
                               double messFee, double discount) {
        super(name, roomRent, messFee);
        this.discount = discount;
    }

    @Override
    public double calculateMonthlyDue() {
        return super.calculateMonthlyDue() - discount;
    }
}
