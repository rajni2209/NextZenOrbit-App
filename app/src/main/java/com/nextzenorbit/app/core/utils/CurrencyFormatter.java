package com.nextzenorbit.app.core.utils;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Currency formatter matching website's Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }).
 */
public final class CurrencyFormatter {

    private CurrencyFormatter() {
        // Utility
    }

    public static String formatInr(double amount) {
        long rounded = Math.round(amount);
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(rounded);
    }
}
