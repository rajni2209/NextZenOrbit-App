package com.nextzenorbit.app.feature.application.ui;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * UI-only country dialing code entries for the combined phone number field picker.
 */
public final class CountryPhoneCode {

    private static final List<CountryPhoneCode> DEFAULT_CODES = Collections.unmodifiableList(
            Arrays.asList(
                    new CountryPhoneCode("\uD83C\uDDFA\uD83C\uDDF8", "United States", "+1"),
                    new CountryPhoneCode("\uD83C\uDDEE\uD83C\uDDF3", "India", "+91"),
                    new CountryPhoneCode("\uD83C\uDDEC\uD83C\uDDE7", "United Kingdom", "+44"),
                    new CountryPhoneCode("\uD83C\uDDE8\uD83C\uDDE6", "Canada", "+1"),
                    new CountryPhoneCode("\uD83C\uDDE6\uD83C\uDDFA", "Australia", "+61"),
                    new CountryPhoneCode("\uD83C\uDDF3\uD83C\uDDFF", "New Zealand", "+64"),
                    new CountryPhoneCode("\uD83C\uDDF8\uD83C\uDDEC", "Singapore", "+65"),
                    new CountryPhoneCode("\uD83C\uDDFF\uD83C\uDDE6", "South Africa", "+27"),
                    new CountryPhoneCode("\uD83C\uDDE9\uD83C\uDDEA", "Germany", "+49"),
                    new CountryPhoneCode("\uD83C\uDDEB\uD83C\uDDF7", "France", "+33"),
                    new CountryPhoneCode("\uD83C\uDDE6\uD83C\uDDEA", "United Arab Emirates", "+971"),
                    new CountryPhoneCode("\uD83C\uDDEF\uD83C\uDDF5", "Japan", "+81")
            )
    );

    private final String flagEmoji;
    private final String countryName;
    private final String dialCode;

    public CountryPhoneCode(
            @NonNull String flagEmoji,
            @NonNull String countryName,
            @NonNull String dialCode
    ) {
        this.flagEmoji = flagEmoji;
        this.countryName = countryName;
        this.dialCode = dialCode;
    }

    @NonNull
    public String getFlagEmoji() {
        return flagEmoji;
    }

    @NonNull
    public String getCountryName() {
        return countryName;
    }

    @NonNull
    public String getDialCode() {
        return dialCode;
    }

    @NonNull
    public String toDisplayOption() {
        return flagEmoji + "   " + countryName + " (" + dialCode + ")";
    }

    @NonNull
    public static List<CountryPhoneCode> getAll() {
        return DEFAULT_CODES;
    }

    @NonNull
    public static List<String> getDisplayOptions() {
        List<String> list = new ArrayList<>(DEFAULT_CODES.size());
        for (CountryPhoneCode item : DEFAULT_CODES) {
            list.add(item.toDisplayOption());
        }
        return list;
    }

    @NonNull
    public static CountryPhoneCode getDefault() {
        return DEFAULT_CODES.get(0);
    }
}
