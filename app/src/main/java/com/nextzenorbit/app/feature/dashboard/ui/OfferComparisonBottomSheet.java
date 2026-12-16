package com.nextzenorbit.app.feature.dashboard.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.BottomSheetOfferComparisonBinding;
import com.nextzenorbit.app.feature.dashboard.model.OfferCalculationResult;
import com.nextzenorbit.app.feature.dashboard.model.OfferComparisonResult;
import com.nextzenorbit.app.feature.dashboard.model.OfferInput;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * BottomSheetDialogFragment displaying side-by-side offer comparison table, winner summaries,
 * and FY 2026-27 calculation disclaimer.
 */
public class OfferComparisonBottomSheet extends BottomSheetDialogFragment {

    @Nullable
    private BottomSheetOfferComparisonBinding binding;
    @Nullable
    private OfferComparisonResult comparisonResult;

    public static OfferComparisonBottomSheet newInstance(@NonNull OfferComparisonResult result) {
        OfferComparisonBottomSheet fragment = new OfferComparisonBottomSheet();
        fragment.setComparisonResult(result);
        return fragment;
    }

    public void setComparisonResult(@Nullable OfferComparisonResult result) {
        this.comparisonResult = result;
    }

    @Override
    public int getTheme() {
        return R.style.ThemeOverlay_NextZenOrbit_BottomSheetDialog;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = BottomSheetOfferComparisonBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupHeader();
        setupWinnerSummary();
        setupComparisonTable();
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog instanceof BottomSheetDialog) {
            BottomSheetDialog bsDialog = (BottomSheetDialog) dialog;
            int pkgResId = getResources().getIdentifier("design_bottom_sheet", "id", requireContext().getPackageName());
            int resId = pkgResId != 0 ? pkgResId : getResources().getIdentifier("design_bottom_sheet", "id", "com.google.android.material");
            View bottomSheet = resId != 0 ? bsDialog.findViewById(resId) : null;
            if (bottomSheet != null) {
                bottomSheet.setBackground(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            }
        }
    }

    private void setupHeader() {
        if (binding == null) {
            return;
        }
        binding.btnSheetClose.setOnClickListener(v -> dismiss());
    }

    private void setupWinnerSummary() {
        if (binding == null || comparisonResult == null) {
            return;
        }
        binding.tvMonthlyWinnerText.setText(comparisonResult.getMonthlyWinnerCallout());
        binding.tvCashWinnerText.setText(comparisonResult.getFirstYearWinnerCallout());
    }

    private void setupComparisonTable() {
        if (binding == null || comparisonResult == null) {
            return;
        }

        TableLayout table = binding.tableComparisonBreakdown;
        table.removeAllViews();

        List<OfferInput> offers = comparisonResult.getOffers();
        List<OfferCalculationResult> results = comparisonResult.getResults();

        if (offers.size() != results.size() || offers.isEmpty()) {
            return;
        }

        Context context = requireContext();
        int activeGreen = Color.parseColor("#4CAF50");
        int textPrimary = ContextCompat.getColor(context, R.color.home_text_primary);
        int textSecondary = ContextCompat.getColor(context, R.color.home_text_secondary);

        // 1. Header Row
        TableRow headerRow = createTableRow(context);
        headerRow.addView(createTableCell(context, "Breakdown", true, textPrimary, 14.5f, false));
        for (OfferInput offer : offers) {
            headerRow.addView(createTableCell(context, "Offer " + offer.getOfferNumber(), true, textPrimary, 14.5f, true));
        }
        table.addView(headerRow);
        addTableDivider(table, context);

        // Max monthly in-hand & max first-year cash
        double maxMonthly = -1;
        double maxCash = -1;
        for (OfferCalculationResult res : results) {
            if (res.getMonthlyInHand() > maxMonthly) maxMonthly = res.getMonthlyInHand();
            if (res.getFirstYearCash() > maxCash) maxCash = res.getFirstYearCash();
        }

        // Row 1: Monthly in-hand
        List<String> monthlyVals = new ArrayList<>();
        List<Boolean> monthlyHighlights = new ArrayList<>();
        for (OfferCalculationResult res : results) {
            monthlyVals.add(formatMoney(res.getMonthlyInHand()));
            monthlyHighlights.add(Math.abs(res.getMonthlyInHand() - maxMonthly) < 1.0);
        }
        addComparisonRow(table, context, "Monthly in-hand", monthlyVals, monthlyHighlights, true, activeGreen, textPrimary);

        // Row 2: First-year cash
        List<String> cashVals = new ArrayList<>();
        List<Boolean> cashHighlights = new ArrayList<>();
        for (OfferCalculationResult res : results) {
            cashVals.add(formatMoney(res.getFirstYearCash()));
            cashHighlights.add(Math.abs(res.getFirstYearCash() - maxCash) < 1.0);
        }
        addComparisonRow(table, context, "First-year cash", cashVals, cashHighlights, true, activeGreen, textPrimary);

        addTableDivider(table, context);

        // Row 3: Annual in-hand (steady state)
        addSimpleRow(table, context, "Annual in-hand (steady state)", results, res -> formatMoney(res.getAnnualInHand()), textSecondary);

        // Row 4: Gross salary
        addSimpleRow(table, context, "Gross salary", results, res -> formatMoney(res.getGrossSalary()), textSecondary);

        // Row 5: Basic
        addSimpleRow(table, context, "Basic", results, res -> formatMoney(res.getBasic()), textSecondary);

        // Row 6: Employer PF
        addSimpleRow(table, context, "Employer PF (in CTC)", results, res -> formatMoney(res.getEmployerPf()), textSecondary);

        // Row 7: Gratuity
        addSimpleRow(table, context, "Gratuity (in CTC)", results, res -> formatMoney(res.getGratuity()), textSecondary);

        // Row 8: Employee PF
        addSimpleRow(table, context, "Your PF contribution", results, res -> formatMoney(res.getEmployeePf()), textSecondary);

        // Row 9: Income Tax on Fixed
        addSimpleRow(table, context, "Income tax on salary", results, res -> formatMoney(res.getTaxOnSalary()), textSecondary);

        // Row 10: Variable after tax
        addSimpleRow(table, context, "Variable after tax", results, res -> formatMoney(res.getVariableAfterTax()), textSecondary);

        // Row 11: Joining bonus after tax
        addSimpleRow(table, context, "Joining bonus after tax", results, res -> formatMoney(res.getJoiningBonusAfterTax()), textSecondary);
    }

    private interface ValueExtractor {
        String extract(OfferCalculationResult result);
    }

    private void addSimpleRow(
            @NonNull TableLayout table,
            @NonNull Context context,
            @NonNull String label,
            @NonNull List<OfferCalculationResult> results,
            @NonNull ValueExtractor extractor,
            int textColor
    ) {
        List<String> values = new ArrayList<>();
        List<Boolean> highlights = new ArrayList<>();
        for (OfferCalculationResult res : results) {
            values.add(extractor.extract(res));
            highlights.add(false);
        }
        addComparisonRow(table, context, label, values, highlights, false, textColor, textColor);
    }

    private void addComparisonRow(
            @NonNull TableLayout table,
            @NonNull Context context,
            @NonNull String label,
            @NonNull List<String> values,
            @NonNull List<Boolean> highlights,
            boolean isBold,
            int highlightColor,
            int normalColor
    ) {
        TableRow row = createTableRow(context);
        row.addView(createTableCell(context, label, isBold, normalColor, 13.5f, false));

        for (int i = 0; i < values.size(); i++) {
            boolean isHighlighted = i < highlights.size() && highlights.get(i);
            int color = isHighlighted ? highlightColor : normalColor;
            row.addView(createTableCell(context, values.get(i), isBold || isHighlighted, color, 13.5f, true));
        }

        table.addView(row);
    }

    @NonNull
    private static TableRow createTableRow(@NonNull Context context) {
        TableRow row = new TableRow(context);
        row.setPadding(0, UiUtils.dpToPxInt(context, 8), 0, UiUtils.dpToPxInt(context, 8));
        return row;
    }

    @NonNull
    private static TextView createTableCell(
            @NonNull Context context,
            @NonNull String text,
            boolean isBold,
            int textColor,
            float textSizeSp,
            boolean alignRight
    ) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        tv.setTextColor(textColor);
        if (isBold) {
            tv.setTypeface(null, Typeface.BOLD);
        }
        if (alignRight) {
            tv.setGravity(android.view.Gravity.END);
            tv.setPadding(UiUtils.dpToPxInt(context, 16), 0, 0, 0);
        } else {
            tv.setGravity(android.view.Gravity.START);
        }
        return tv;
    }

    private static void addTableDivider(@NonNull TableLayout table, @NonNull Context context) {
        View div = new View(context);
        div.setLayoutParams(new TableLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                UiUtils.dpToPxInt(context, 1)
        ));
        div.setBackgroundColor(ContextCompat.getColor(context, R.color.home_border_subtle));
        table.addView(div);
    }

    @NonNull
    private static String formatMoney(double val) {
        return String.format(Locale.US, "₹%,.0f", val);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
