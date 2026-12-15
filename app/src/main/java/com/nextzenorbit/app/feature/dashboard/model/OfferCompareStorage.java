package com.nextzenorbit.app.feature.dashboard.model;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Local storage manager persisting candidate offer inputs in SharedPreferences.
 */
public final class OfferCompareStorage {

    private static final String PREFS_NAME = "nextzen_orbit_offer_compare_prefs";
    private static final String KEY_OFFER_COUNT = "offer_count";

    private OfferCompareStorage() {
        // Utility
    }

    public static void saveOffers(@NonNull Context context, @NonNull List<OfferInput> offers) {
        SharedPreferences.Editor editor = getPreferences(context).edit();
        editor.putInt(KEY_OFFER_COUNT, offers.size());

        for (int i = 0; i < offers.size(); i++) {
            OfferInput offer = offers.get(i);
            String prefix = "offer_" + i + "_";
            editor.putInt(prefix + "num", offer.getOfferNumber());
            editor.putLong(prefix + "ctc", Double.doubleToRawLongBits(offer.getAnnualCtc()));
            editor.putLong(prefix + "variable", Double.doubleToRawLongBits(offer.getVariablePay()));
            editor.putLong(prefix + "basic_pct", Double.doubleToRawLongBits(offer.getBasicPercentage()));
            editor.putLong(prefix + "pt", Double.doubleToRawLongBits(offer.getProfessionalTax()));
            editor.putLong(prefix + "bonus", Double.doubleToRawLongBits(offer.getJoiningBonus()));
            editor.putLong(prefix + "buyout", Double.doubleToRawLongBits(offer.getNoticeBuyout()));
            editor.putBoolean(prefix + "pf_cap", offer.isPfWageCap());
            editor.putString(prefix + "tax_regime", offer.getTaxRegime());
            editor.putBoolean(prefix + "is_expanded", offer.isExpanded());
        }
        editor.apply();
    }

    @NonNull
    public static List<OfferInput> loadOffers(@NonNull Context context) {
        SharedPreferences prefs = getPreferences(context);
        int count = prefs.getInt(KEY_OFFER_COUNT, 0);

        if (count <= 0) {
            List<OfferInput> defaults = new ArrayList<>();
            defaults.add(new OfferInput(1));
            return defaults;
        }

        List<OfferInput> offers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String prefix = "offer_" + i + "_";
            int num = prefs.getInt(prefix + "num", i + 1);
            OfferInput offer = new OfferInput(num);

            if (prefs.contains(prefix + "ctc")) {
                offer.setAnnualCtc(Double.longBitsToDouble(prefs.getLong(prefix + "ctc", Double.doubleToRawLongBits(1200000))));
            }
            if (prefs.contains(prefix + "variable")) {
                offer.setVariablePay(Double.longBitsToDouble(prefs.getLong(prefix + "variable", 0)));
            }
            if (prefs.contains(prefix + "basic_pct")) {
                offer.setBasicPercentage(Double.longBitsToDouble(prefs.getLong(prefix + "basic_pct", Double.doubleToRawLongBits(40))));
            }
            if (prefs.contains(prefix + "pt")) {
                offer.setProfessionalTax(Double.longBitsToDouble(prefs.getLong(prefix + "pt", Double.doubleToRawLongBits(2400))));
            }
            if (prefs.contains(prefix + "bonus")) {
                offer.setJoiningBonus(Double.longBitsToDouble(prefs.getLong(prefix + "bonus", 0)));
            }
            if (prefs.contains(prefix + "buyout")) {
                offer.setNoticeBuyout(Double.longBitsToDouble(prefs.getLong(prefix + "buyout", 0)));
            }
            offer.setPfWageCap(prefs.getBoolean(prefix + "pf_cap", true));
            offer.setTaxRegime(prefs.getString(prefix + "tax_regime", "New regime"));
            offer.setExpanded(prefs.getBoolean(prefix + "is_expanded", i == 0));

            offers.add(offer);
        }
        return offers;
    }

    @NonNull
    private static SharedPreferences getPreferences(@NonNull Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
