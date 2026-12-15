package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.NonNull;

import com.nextzenorbit.app.core.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result model for side-by-side offer comparison, including winner callout text matching website logic 100%.
 */
public class OfferComparisonResult {

    private final List<OfferInput> offers;
    private final List<OfferCalculationResult> results;
    private final String monthlyWinnerCallout;
    private final String firstYearWinnerCallout;

    public OfferComparisonResult(@NonNull List<OfferInput> offers, @NonNull List<OfferCalculationResult> results) {
        this.offers = offers;
        this.results = results;
        this.monthlyWinnerCallout = computeMonthlyWinnerCallout(offers, results);
        this.firstYearWinnerCallout = computeFirstYearWinnerCallout(offers, results);
    }

    @NonNull
    public List<OfferInput> getOffers() {
        return offers;
    }

    @NonNull
    public List<OfferCalculationResult> getResults() {
        return results;
    }

    @NonNull
    public String getMonthlyWinnerCallout() {
        return monthlyWinnerCallout;
    }

    @NonNull
    public String getFirstYearWinnerCallout() {
        return firstYearWinnerCallout;
    }

    private static String computeMonthlyWinnerCallout(@NonNull List<OfferInput> offers, @NonNull List<OfferCalculationResult> results) {
        if (results.size() < 2) {
            return "";
        }

        // Rank offers by unrounded monthly in-hand descending
        List<OfferPair> pairs = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            pairs.add(new OfferPair(offers.get(i), results.get(i)));
        }
        Collections.sort(pairs, (p1, p2) -> Double.compare(p2.result.getMonthlyInHand(), p1.result.getMonthlyInHand()));

        OfferPair top = pairs.get(0);
        OfferPair second = pairs.get(1);

        double gap = top.result.getMonthlyInHand() - second.result.getMonthlyInHand();
        if (Math.round(gap) == 0) {
            return "These offers pay the same monthly in-hand. Compare first-year cash and the role itself.";
        } else {
            String monthlyGapStr = CurrencyFormatter.formatInr(gap);
            String annualGapStr = CurrencyFormatter.formatInr(gap * 12.0);
            return "Offer " + top.offer.getOfferNumber() + " pays " + monthlyGapStr + " more per month in hand than Offer " + second.offer.getOfferNumber() + " (" + annualGapStr + " a year).";
        }
    }

    private static String computeFirstYearWinnerCallout(@NonNull List<OfferInput> offers, @NonNull List<OfferCalculationResult> results) {
        if (results.size() < 2) {
            return "";
        }

        List<OfferPair> pairs = new ArrayList<>();
        for (int i = 0; i < results.size(); i++) {
            pairs.add(new OfferPair(offers.get(i), results.get(i)));
        }
        Collections.sort(pairs, (p1, p2) -> Double.compare(p2.result.getFirstYearCash(), p1.result.getFirstYearCash()));

        OfferPair top = pairs.get(0);
        OfferPair second = pairs.get(1);

        double gap = top.result.getFirstYearCash() - second.result.getFirstYearCash();
        if (Math.round(gap) == 0) {
            return "These offers have the same first-year cash.";
        } else {
            String maxCashStr = CurrencyFormatter.formatInr(top.result.getFirstYearCash());
            return "Offer " + top.offer.getOfferNumber() + " has the best first-year cash (" + maxCashStr + ").";
        }
    }

    private static final class OfferPair {
        final OfferInput offer;
        final OfferCalculationResult result;

        OfferPair(OfferInput offer, OfferCalculationResult result) {
            this.offer = offer;
            this.result = result;
        }
    }
}
