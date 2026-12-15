package com.hostel.settle;

import com.hostel.expense.ExpenseLedger;

public class RoommateExpenseThread extends Thread {
    private final ExpenseLedger ledger;
    private final int roommateIndex;
    private final double[] balances;

    public RoommateExpenseThread(ExpenseLedger ledger, int roommateIndex,
                                 double[] balances) {
        this.ledger = ledger;
        this.roommateIndex = roommateIndex;
        this.balances = balances;
    }

    @Override
    public void run() {
        double paid = ledger.getTotalByRoommate(roommateIndex);
        double share = ledger.getGrandTotal() / ledger.getRoommateCount();
        balances[roommateIndex] = paid - share;
    }
}
