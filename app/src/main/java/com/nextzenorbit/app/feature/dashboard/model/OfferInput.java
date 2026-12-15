package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.NonNull;

/**
 * Model representing user input parameters for a single job offer,
 * strictly matching the website's OfferInput interface.
 */
public class OfferInput {

    private int offerNumber;
    private double annualCtc;
    private double variablePay;
    private double basicPercentage;
    private double professionalTax;
    private double oldRegimeDeductions;
    private double joiningBonus;
    private double noticeBuyout;
    private boolean pfWageCap;
    @NonNull
    private String taxRegime;
    private boolean isExpanded;

    public OfferInput(int offerNumber) {
        this.offerNumber = offerNumber;
        this.annualCtc = 1200000;
        this.variablePay = 0;
        this.basicPercentage = 40;
        this.professionalTax = 2400;
        this.oldRegimeDeductions = 0;
        this.joiningBonus = 0;
        this.noticeBuyout = 0;
        this.pfWageCap = true;
        this.taxRegime = "New regime";
        this.isExpanded = true;
    }

    public int getOfferNumber() {
        return offerNumber;
    }

    public void setOfferNumber(int offerNumber) {
        this.offerNumber = offerNumber;
    }

    public double getAnnualCtc() {
        return annualCtc;
    }

    public void setAnnualCtc(double annualCtc) {
        this.annualCtc = annualCtc;
    }

    public double getVariablePay() {
        return variablePay;
    }

    public void setVariablePay(double variablePay) {
        this.variablePay = variablePay;
    }

    public double getBasicPercentage() {
        return basicPercentage;
    }

    public void setBasicPercentage(double basicPercentage) {
        this.basicPercentage = basicPercentage;
    }

    public double getProfessionalTax() {
        return professionalTax;
    }

    public void setProfessionalTax(double professionalTax) {
        this.professionalTax = professionalTax;
    }

    public double getOldRegimeDeductions() {
        return oldRegimeDeductions;
    }

    public void setOldRegimeDeductions(double oldRegimeDeductions) {
        this.oldRegimeDeductions = oldRegimeDeductions;
    }

    public double getJoiningBonus() {
        return joiningBonus;
    }

    public void setJoiningBonus(double joiningBonus) {
        this.joiningBonus = joiningBonus;
    }

    public double getNoticeBuyout() {
        return noticeBuyout;
    }

    public void setNoticeBuyout(double noticeBuyout) {
        this.noticeBuyout = noticeBuyout;
    }

    public boolean isPfWageCap() {
        return pfWageCap;
    }

    public void setPfWageCap(boolean pfWageCap) {
        this.pfWageCap = pfWageCap;
    }

    @NonNull
    public String getTaxRegime() {
        return taxRegime;
    }

    public void setTaxRegime(@NonNull String taxRegime) {
        this.taxRegime = taxRegime;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
