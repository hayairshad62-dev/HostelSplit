package com.hostel.expense;

import com.hostel.exception.InvalidSplitException;
import com.hostel.exception.NegativeAmountException;

public class Expense implements Splittable {
    private final double amount;
    private final String paidBy;
    private final String description;
    private final ExpenseCategory category;

    public Expense(double amount, String paidBy, String description)
            throws NegativeAmountException {
        if (amount < 0) throw new NegativeAmountException("Expense cannot be negative.");
        if (paidBy == null || paidBy.trim().isEmpty())
            throw new IllegalArgumentException("Payer name cannot be empty.");
        if (description == null || description.trim().isEmpty())
            throw new IllegalArgumentException("Description cannot be empty.");
        this.amount = amount;
        this.paidBy = paidBy.trim();
        this.description = description.trim();
        this.category = identifyCategory(this.description);
    }

    private static ExpenseCategory identifyCategory(String description) {
        String d = description.toUpperCase();
        if (d.contains("WIFI") || d.contains("WI-FI")) return ExpenseCategory.WIFI_BILL;
        if (d.contains("GROCERY")) return ExpenseCategory.GROCERIES;
        if (d.contains("OUTING") || d.contains("MOVIE") || d.contains("TRIP"))
            return ExpenseCategory.OUTING;
        return ExpenseCategory.FOOD;
    }

    public double getAmount() { return amount; }
    public String getPaidBy() { return paidBy; }
    public String getDescription() { return description; }
    public ExpenseCategory getCategory() { return category; }

    @Override
    public double split(int roommates) throws InvalidSplitException {
        if (roommates <= 0)
            throw new InvalidSplitException("Roommate count must be positive.");
        return amount / roommates;
    }

    public static Expense parseInput(String input)
            throws NegativeAmountException, InvalidSplitException {
        if (input == null) throw new InvalidSplitException("Input cannot be empty.");
        String[] p = input.trim().split(":", 4);
        if (p.length != 4 || !p[0].equalsIgnoreCase("PAID"))
            throw new InvalidSplitException("Use PAID:amount:NAME:DESCRIPTION");
        try {
            return new Expense(Double.parseDouble(p[1]), p[2], p[3]);
        } catch (NumberFormatException e) {
            throw new InvalidSplitException("Amount must be a valid number.");
        }
    }
}
