package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.NonNull;

/**
 * Authoritative Indian Income Tax FY 2026-27 calculation engine matching the website implementation 100%.
 */
public final class IncomeTaxCalculator {

    public static final String TAX_YEAR = "FY 2026-27";
    public static final double CESS = 0.04;

    // Slabs: [upTo, rate]
    private static final double[][] NEW_REGIME_SLABS = {
            {400000.0, 0.0},
            {800000.0, 0.05},
            {1200000.0, 0.10},
            {1600000.0, 0.15},
            {2000000.0, 0.20},
            {2400000.0, 0.25},
            {Double.POSITIVE_INFINITY, 0.30}
    };

    private static final double[][] OLD_REGIME_SLABS = {
            {250000.0, 0.0},
            {500000.0, 0.05},
            {1000000.0, 0.20},
            {Double.POSITIVE_INFINITY, 0.30}
    };

    // Surcharge thresholds in descending order: [threshold, rate]
    private static final double[][] NEW_REGIME_SURCHARGE = {
            {50000000.0, 0.25}, // > 5 Cr
            {20000000.0, 0.25}, // > 2 Cr
            {10000000.0, 0.15}, // > 1 Cr
            {5000000.0, 0.10}   // > 50 L
    };

    private static final double[][] OLD_REGIME_SURCHARGE = {
            {50000000.0, 0.37}, // > 5 Cr
            {20000000.0, 0.25}, // > 2 Cr
            {10000000.0, 0.15}, // > 1 Cr
            {5000000.0, 0.10}   // > 50 L
    };

    private IncomeTaxCalculator() {
        // Utility
    }

    /**
     * Ports website's slabTax function.
     */
    private static double slabTax(double income, double[][] slabs) {
        double tax = 0;
        double floor = 0;
        for (double[] slab : slabs) {
            double upTo = slab[0];
            double rate = slab[1];
            if (income <= floor) break;
            tax += (Math.min(income, upTo) - floor) * rate;
            floor = upTo;
        }
        return tax;
    }

    /**
     * Ports website's incomeTax function. Returns rounded annual income tax.
     */
    public static double incomeTax(double taxableIncome, @NonNull String regime) {
        boolean isNewRegime = "new".equalsIgnoreCase(regime) || "New regime".equalsIgnoreCase(regime);
        double income = Math.max(0, taxableIncome);
        double[][] slabs = isNewRegime ? NEW_REGIME_SLABS : OLD_REGIME_SLABS;
        double rebateLimit = isNewRegime ? 1200000.0 : 500000.0;
        double[][] surchargeRules = isNewRegime ? NEW_REGIME_SURCHARGE : OLD_REGIME_SURCHARGE;

        double tax = slabTax(income, slabs);

        if (income <= rebateLimit) {
            tax = 0;
        } else if (isNewRegime) {
            tax = Math.min(tax, income - rebateLimit);
        }

        double surchargeRate = 0;
        for (double[] rule : surchargeRules) {
            if (income > rule[0]) {
                surchargeRate = rule[1];
                break;
            }
        }

        tax *= (1.0 + surchargeRate);

        return Math.round(tax * (1.0 + CESS));
    }
}
