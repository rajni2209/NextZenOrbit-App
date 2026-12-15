package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.NonNull;

/**
 * Authoritative salary breakdown calculation engine matching the website's breakdownOffer function 100%.
 */
public final class OfferCalculator {

    public static final double PF_RATE = 0.12;
    public static final double PF_WAGE_CAP_MONTHLY = 15000;
    public static final double GRATUITY_RATE = 0.0481;
    public static final double SECTION_80C_CAP = 150000;
    public static final double STANDARD_DEDUCTION_NEW = 75000;
    public static final double STANDARD_DEDUCTION_OLD = 50000;

    private OfferCalculator() {
        // Utility
    }

    @NonNull
    public static OfferCalculationResult calculate(@NonNull OfferInput input) {
        double ctc = Math.max(0, input.getAnnualCtc());
        double variable = Math.min(Math.max(0, input.getVariablePay()), ctc);
        double fixed = ctc - variable;

        double basicPercent = Math.min(Math.max(input.getBasicPercentage(), 0), 100);
        double basic = fixed * basicPercent / 100.0;

        double pfWage = input.isPfWageCap()
                ? Math.min(basic, PF_WAGE_CAP_MONTHLY * 12.0)
                : basic;

        double employerPf = pfWage * PF_RATE;
        double gratuity = basic * GRATUITY_RATE;
        double grossSalary = Math.max(0, fixed - employerPf - gratuity);

        double employeePf = pfWage * PF_RATE;
        double professionalTax = Math.max(0, input.getProfessionalTax());

        boolean isOldRegime = "old".equalsIgnoreCase(input.getTaxRegime()) || "Old regime".equalsIgnoreCase(input.getTaxRegime());
        String regimeKey = isOldRegime ? "old" : "new";
        double standardDeduction = isOldRegime ? STANDARD_DEDUCTION_OLD : STANDARD_DEDUCTION_NEW;

        double deductions = standardDeduction + (
                isOldRegime
                        ? professionalTax + Math.min(SECTION_80C_CAP, employeePf) + Math.max(0, input.getOldRegimeDeductions())
                        : 0
        );

        // Helper taxable function: grossSalary + extra - deductions
        double taxOnSalary = IncomeTaxCalculator.incomeTax(grossSalary - deductions, regimeKey);

        double taxOnFixedPlusVar = IncomeTaxCalculator.incomeTax((grossSalary + variable) - deductions, regimeKey);
        double variableAfterTax = variable - (taxOnFixedPlusVar - taxOnSalary);

        double joiningBonus = Math.max(0, input.getJoiningBonus());
        double taxOnFixedPlusVarPlusBonus = IncomeTaxCalculator.incomeTax((grossSalary + variable + joiningBonus) - deductions, regimeKey);
        double joiningBonusAfterTax = joiningBonus - (taxOnFixedPlusVarPlusBonus - taxOnFixedPlusVar);

        double monthlyInHand = (grossSalary - employeePf - professionalTax - taxOnSalary) / 12.0;
        double annualInHand = monthlyInHand * 12.0 + variableAfterTax;
        double firstYearCash = annualInHand + joiningBonusAfterTax - Math.max(0, input.getNoticeBuyout());

        return new OfferCalculationResult(
                basic,
                employerPf,
                gratuity,
                grossSalary,
                employeePf,
                professionalTax,
                taxOnSalary,
                monthlyInHand,
                variableAfterTax,
                joiningBonusAfterTax,
                annualInHand,
                firstYearCash
        );
    }
}
