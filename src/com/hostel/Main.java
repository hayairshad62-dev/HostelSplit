package com.hostel;

import java.util.Scanner;
import com.hostel.room.*;
import com.hostel.expense.*;
import com.hostel.settle.*;
import com.hostel.exception.*;

public class Main {
    private static final String LINE = "────────────────────────────────────────────────────────────";

    public static double calculateLatePenalty(int days) {
        if (days <= 0) return 0;
        return 50 + calculateLatePenalty(days - 1);
    }

    private static int findRoommate(String[] names, String name) {
        for (int i = 0; i < names.length; i++)
            if (names[i].equalsIgnoreCase(name.trim())) return i;
        return -1;
    }

    private static void heading(String title) {
        System.out.println("\n" + LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            System.out.println("\n╔══════════════════════════════════════════════════════════╗");
            System.out.println("║                 HOSTELSPLIT  |  EXPENSES                 ║");
            System.out.println("║             Simple, clear roommate settlements          ║");
            System.out.println("╚══════════════════════════════════════════════════════════╝");

            heading("1. ROOMMATE SETUP");
            System.out.print("Number of roommates: ");
            int n = Integer.parseInt(sc.nextLine().trim());
            if (n <= 0) throw new InvalidSplitException("Roommate count must be positive.");

            String[] names = new String[n];
            for (int i = 0; i < n; i++) {
                System.out.print("Name of roommate " + (i + 1) + ": ");
                names[i] = sc.nextLine().trim();
                if (names[i].isEmpty()) throw new InvalidSplitException("Name cannot be empty.");
                for (int j = 0; j < i; j++)
                    if (names[i].equalsIgnoreCase(names[j]))
                        throw new InvalidSplitException("Duplicate roommate name: " + names[i]);
            }
            System.out.print("Number of days to track: ");
            int days = Integer.parseInt(sc.nextLine().trim());
            if (days <= 0) throw new InvalidSplitException("Number of days must be positive.");

            ExpenseLedger ledger = new ExpenseLedger(n, days);
            System.out.print("Number of expenses: ");
            int expenseCount = Integer.parseInt(sc.nextLine().trim());
            if (expenseCount < 0) throw new InvalidSplitException("Expense count cannot be negative.");

            heading("2. ADD SHARED EXPENSES");
            System.out.println("Format: PAID:amount:NAME:DESCRIPTION");
            for (int i = 0; i < expenseCount; i++) {
                System.out.println("\nExpense " + (i + 1) + " of " + expenseCount);
                System.out.print("Expense details: ");
                Expense expense = Expense.parseInput(sc.nextLine());
                int payerIndex = findRoommate(names, expense.getPaidBy());
                if (payerIndex == -1)
                    throw new InvalidSplitException("Payer is not in the roommate list: " + expense.getPaidBy());
                System.out.print("Day number (1-" + days + "): ");
                int day = Integer.parseInt(sc.nextLine().trim()) - 1;
                if (day < 0 || day >= days)
                    throw new InvalidSplitException("Day number is outside the selected range.");
                ledger.addExpense(payerIndex, day, expense.getAmount());
                System.out.printf("  ✓ Added: %-22s  Rs. %10.2f  (%s)%n",
                    expense.getDescription(), expense.getAmount(), expense.getCategory());
            }

            System.out.print("\nNumber of late days for penalty calculation: ");
            int lateDays = Integer.parseInt(sc.nextLine().trim());
            if (lateDays < 0) throw new InvalidSplitException("Late days cannot be negative.");

            heading("3. SHARED EXPENSE SUMMARY");
            System.out.printf("  %-34s Rs. %12.2f%n", "Total shared expenses", ledger.getGrandTotal());
            System.out.printf("  %-34s Rs. %12.2f%n", "Equal share per roommate", ledger.getGrandTotal() / n);
            System.out.printf("  %-34s Rs. %12.2f%n", "Late-payment penalty (Rs. 50/day)", calculateLatePenalty(lateDays));

            heading("4. MONTHLY ROOMMATE DUES");
            double[] monthlyDues = new double[n];
            System.out.printf("  %-18s %12s %12s %12s%n", "ROOMMATE", "ROOM RENT", "MESS FEE", "MONTHLY DUE");
            System.out.println("  " + "-".repeat(56));
            for (int i = 0; i < n; i++) {
                System.out.println("\nDetails for " + names[i]);
                System.out.print("  Room rent (Rs.): ");
                double rent = Double.parseDouble(sc.nextLine().trim());
                System.out.print("  Mess fee (Rs.): ");
                double mess = Double.parseDouble(sc.nextLine().trim());
                System.out.print("  Discount (Rs., enter 0 if none): ");
                double discount = Double.parseDouble(sc.nextLine().trim());
                if (rent < 0 || mess < 0 || discount < 0)
                    throw new NegativeAmountException("Monthly amounts cannot be negative.");
                HostelMember member = new MessCommitteeMember(names[i], rent, mess, discount);
                monthlyDues[i] = member.calculateMonthlyDue();
                System.out.printf("  %-18s %12.2f %12.2f %12.2f%n", names[i], rent, mess, monthlyDues[i]);
            }

            double[] balances = new double[n];
            Thread[] workers = new Thread[n];
            heading("5. SETTLEMENT CALCULATION");
            System.out.println("  Processing roommate balances concurrently...");
            for (int i = 0; i < n; i++) {
                workers[i] = new RoommateExpenseThread(ledger, i, balances);
                workers[i].start();
            }
            Thread notifier = new SettlementNotifierThread(workers, balances, names);
            notifier.start();
            notifier.join();
            System.out.println("\n  Thank you for using HostelSplit!\n");
        } catch (NegativeAmountException | InvalidSplitException e) {
            System.out.println("\n[INPUT ERROR] " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("\n[INPUT ERROR] Please enter a valid number.");
        } catch (InterruptedException e) {
            System.out.println("\n[ERROR] Program interrupted.");
            Thread.currentThread().interrupt();
        } finally {
            sc.close();
        }
    }
}
