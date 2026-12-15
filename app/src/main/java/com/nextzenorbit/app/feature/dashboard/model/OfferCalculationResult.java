package com.nextzenorbit.app.feature.dashboard.model;

/**
 * Result model holding calculated breakdown values for an offer,
 * strictly matching the website's OfferBreakdown properties.
 */
public class OfferCalculationResult {

    private final double basic;
    private final double employerPf;
    private final double gratuity;
    private final double grossSalary;
    private final double employeePf;
    private final double professionalTax;
    private final double taxOnSalary;
    private final double monthlyInHand;
    private final double variableAfterTax;
    private final double joiningBonusAfterTax;
    private final double annualInHand;
    private final double firstYearCash;

    public OfferCalculationResult(
            double basic,
            double employerPf,
            double gratuity,
            double grossSalary,
            double employeePf,
            double professionalTax,
            double taxOnSalary,
            double monthlyInHand,
            double variableAfterTax,
            double joiningBonusAfterTax,
            double annualInHand,
            double firstYearCash
    ) {
        this.basic = basic;
        this.employerPf = employerPf;
        this.gratuity = gratuity;
        this.grossSalary = grossSalary;
        this.employeePf = employeePf;
        this.professionalTax = professionalTax;
        this.taxOnSalary = taxOnSalary;
        this.monthlyInHand = monthlyInHand;
        this.variableAfterTax = variableAfterTax;
        this.joiningBonusAfterTax = joiningBonusAfterTax;
        this.annualInHand = annualInHand;
        this.firstYearCash = firstYearCash;
    }

    public double getBasic() {
        return basic;
    }

    public double getEmployerPf() {
        return employerPf;
    }

    public double getGratuity() {
        return gratuity;
    }

    public double getGrossSalary() {
        return grossSalary;
    }

    public double getEmployeePf() {
        return employeePf;
    }

    public double getProfessionalTax() {
        return professionalTax;
    }

    public double getTaxOnSalary() {
        return taxOnSalary;
    }

    public double getMonthlyInHand() {
        return monthlyInHand;
    }

    public double getVariableAfterTax() {
        return variableAfterTax;
    }

    public double getJoiningBonusAfterTax() {
        return joiningBonusAfterTax;
    }

    public double getAnnualInHand() {
        return annualInHand;
    }

    public double getFirstYearCash() {
        return firstYearCash;
    }
}
