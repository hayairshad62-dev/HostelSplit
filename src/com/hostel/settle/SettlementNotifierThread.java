package com.hostel.settle;

public class SettlementNotifierThread extends Thread {
    private final Thread[] roommateThreads;
    private final double[] balances;
    private final String[] names;

    public SettlementNotifierThread(Thread[] roommateThreads, double[] balances, String[] names) {
        this.roommateThreads = roommateThreads;
        this.balances = balances;
        this.names = names;
    }

    @Override
    public void run() {
        try {
            for (Thread t : roommateThreads) t.join();
            System.out.println("\n╔══════════════════════════════════════════════════════════╗");
            System.out.println("║                    FINAL SETTLEMENT                     ║");
            System.out.println("╚══════════════════════════════════════════════════════════╝");
            System.out.printf("  %-22s %-18s %14s%n", "ROOMMATE", "STATUS", "AMOUNT (Rs.)");
            System.out.println("  " + "-".repeat(56));
            for (int i = 0; i < balances.length; i++) {
                String status;
                double amount;
                if (balances[i] > 0.000001) { status = "RECEIVES"; amount = balances[i]; }
                else if (balances[i] < -0.000001) { status = "PAYS"; amount = -balances[i]; }
                else { status = "SETTLED"; amount = 0; }
                System.out.printf("  %-22s %-18s %14.2f%n", names[i], status, amount);
            }
            System.out.println("\n  Settlement calculation completed successfully.");
        } catch (InterruptedException e) {
            System.out.println("\nSettlement notification interrupted.");
            Thread.currentThread().interrupt();
        }
    }
}
