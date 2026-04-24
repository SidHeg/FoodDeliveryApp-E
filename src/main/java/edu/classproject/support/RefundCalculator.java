package edu.classproject.support;

public class RefundCalculator {
    private static final double MAX_REFUND_LIMIT = 10_000.0;

    /** Returns the approved refund amount, capped at the max limit. */
    public double calculate(double requestedAmount) {
        return Math.min(requestedAmount, MAX_REFUND_LIMIT);
    }

    public boolean isWithinLimit(double amount) {
        return amount > 0 && amount <= MAX_REFUND_LIMIT;
    }
}
