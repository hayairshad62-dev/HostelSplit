package com.hostel.expense;

public class ExpenseLedger {
    private final double[][] expenses; // expenses[roommate][day]

    public ExpenseLedger(int roommates, int days) {
        if (roommates <= 0 || days <= 0)
            throw new IllegalArgumentException("Roommates and days must be positive.");
        expenses = new double[roommates][days];
    }

    public synchronized void addExpense(int roommate, int day, double amount) {
        if (roommate < 0 || roommate >= expenses.length
                || day < 0 || day >= expenses[roommate].length)
            throw new IndexOutOfBoundsException("Invalid roommate/day index.");
        if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative.");
        expenses[roommate][day] += amount;
    }

    public synchronized double getTotalByRoommate(int roommate) {
        double total = 0;
        for (double amount : expenses[roommate]) total += amount;
        return total;
    }

    public synchronized double getGrandTotal() {
        double total = 0;
        for (int i = 0; i < expenses.length; i++)
            total += getTotalByRoommate(i);
        return total;
    }

    public int getRoommateCount() { return expenses.length; }
}
