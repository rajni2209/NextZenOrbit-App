package com.nextzenorbit.app.feature.dashboard.model;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying calculation parity between NextZen Orbit website and Android application.
 */
public class OfferCalculatorTest {

    private static final double TOLERANCE = 0.01;

    /**
     * Mandatory Reference Test Case (Section 17):
     * Annual CTC: ₹12,00,000
     * Variable pay: ₹0
     * Basic percentage: 40%
     * Professional tax: ₹2,400
     * Joining bonus: ₹0
     * Notice buyout: ₹0
     * PF wage cap: Enabled
     * Tax regime: New
     * Other deductions: ₹0
     */
    @Test
    public void testMandatoryReferenceTestCase() {
        OfferInput offer = new OfferInput(1);
        offer.setAnnualCtc(1200000);
        offer.setVariablePay(0);
        offer.setBasicPercentage(40);
        offer.setProfessionalTax(2400);
        offer.setJoiningBonus(0);
        offer.setNoticeBuyout(0);
        offer.setPfWageCap(true);
        offer.setTaxRegime("New regime");
        offer.setOldRegimeDeductions(0);

        OfferCalculationResult res = OfferCalculator.calculate(offer);

        assertNotNull(res);
        assertEquals(480000.0, res.getBasic(), TOLERANCE);
        assertEquals(21600.0, res.getEmployerPf(), TOLERANCE);
        assertEquals(23088.0, res.getGratuity(), TOLERANCE);
        assertEquals(1155312.0, res.getGrossSalary(), TOLERANCE);
        assertEquals(21600.0, res.getEmployeePf(), TOLERANCE);
        assertEquals(2400.0, res.getProfessionalTax(), TOLERANCE);
        assertEquals(0.0, res.getTaxOnSalary(), TOLERANCE);
        assertEquals(94276.0, Math.round(res.getMonthlyInHand()), TOLERANCE);
        assertEquals(0.0, res.getVariableAfterTax(), TOLERANCE);
        assertEquals(0.0, res.getJoiningBonusAfterTax(), TOLERANCE);
        assertEquals(1131312.0, Math.round(res.getAnnualInHand()), TOLERANCE);
        assertEquals(1131312.0, Math.round(res.getFirstYearCash()), TOLERANCE);
    }

    @Test
    public void test6LakhCtcNewRegime() {
        OfferInput offer = new OfferInput(1);
        offer.setAnnualCtc(600000);
        offer.setVariablePay(0);
        offer.setBasicPercentage(40);
        offer.setProfessionalTax(2400);
        offer.setTaxRegime("New regime");

        OfferCalculationResult res = OfferCalculator.calculate(offer);

        assertEquals(0.0, res.getTaxOnSalary(), TOLERANCE);
        assertTrue(res.getMonthlyInHand() > 0);
    }

    @Test
    public void testOldRegimeWithDeductions() {
        OfferInput offer = new OfferInput(1);
        offer.setAnnualCtc(1500000);
        offer.setVariablePay(0);
        offer.setBasicPercentage(50);
        offer.setProfessionalTax(2400);
        offer.setTaxRegime("Old regime");
        offer.setOldRegimeDeductions(100000);

        OfferCalculationResult res = OfferCalculator.calculate(offer);

        assertNotNull(res);
        assertTrue(res.getGrossSalary() > 0);
        assertTrue(res.getTaxOnSalary() > 0);
    }

    @Test
    public void testVariablePayAndJoiningBonus() {
        OfferInput offer = new OfferInput(1);
        offer.setAnnualCtc(2000000);
        offer.setVariablePay(300000);
        offer.setBasicPercentage(40);
        offer.setJoiningBonus(100000);
        offer.setNoticeBuyout(50000);
        offer.setTaxRegime("New regime");

        OfferCalculationResult res = OfferCalculator.calculate(offer);

        assertNotNull(res);
        assertTrue(res.getVariableAfterTax() > 0 && res.getVariableAfterTax() <= 300000);
        assertTrue(res.getJoiningBonusAfterTax() > 0 && res.getJoiningBonusAfterTax() <= 100000);
        assertTrue(res.getFirstYearCash() > 0);
    }

    @Test
    public void testWinnerDetectionParity() {
        OfferInput o1 = new OfferInput(1);
        o1.setAnnualCtc(1200000);

        OfferInput o2 = new OfferInput(2);
        o2.setAnnualCtc(1500000);

        OfferCalculationResult r1 = OfferCalculator.calculate(o1);
        OfferCalculationResult r2 = OfferCalculator.calculate(o2);

        OfferComparisonResult comp = new OfferComparisonResult(
                Arrays.asList(o1, o2),
                Arrays.asList(r1, r2)
        );

        assertNotNull(comp.getMonthlyWinnerCallout());
        assertTrue(comp.getMonthlyWinnerCallout().contains("Offer 2 pays"));
    }
}
