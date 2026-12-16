package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.nextzenorbit.app.R;
import com.nextzenorbit.app.core.utils.CurrencyFormatter;
import com.nextzenorbit.app.core.utils.UiUtils;
import com.nextzenorbit.app.databinding.FragmentOfferCompareBinding;
import com.nextzenorbit.app.feature.application.ui.BottomSheetSelectionDialog;
import com.nextzenorbit.app.feature.dashboard.model.OfferCalculationResult;
import com.nextzenorbit.app.feature.dashboard.model.OfferCalculator;
import com.nextzenorbit.app.feature.dashboard.model.OfferCompareStorage;
import com.nextzenorbit.app.feature.dashboard.model.OfferComparisonResult;
import com.nextzenorbit.app.feature.dashboard.model.OfferInput;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Offer Compare Fragment providing salary inputs, real-time in-hand calculation previews,
 * expandable/collapsible offer cards (up to 3 offers), local SharedPreferences persistence,
 * and a side-by-side comparison modal bottom sheet.
 */
public class OfferCompareFragment extends Fragment {

    private static final float PRESS_SCALE = 0.96f;
    private static final List<String> TAX_REGIME_OPTIONS = Arrays.asList("New regime", "Old regime");

    @Nullable
    private FragmentOfferCompareBinding binding;
    private final List<OfferInput> offers = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentOfferCompareBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (binding != null) {
            binding.nsvOfferCompareContent.setVerticalScrollBarEnabled(false);
            binding.nsvOfferCompareContent.setHorizontalScrollBarEnabled(false);
        }
        applyWindowInsets();
        loadSavedOffers();
        renderOffers();
        setupActionButtons();
    }

    /**
     * Smoothly scrolls the offer compare content back to the top.
     */
    public void scrollToTop() {
        if (binding != null) {
            binding.nsvOfferCompareContent.smoothScrollTo(0, 0);
        }
    }

    private void applyWindowInsets() {
        if (binding == null) {
            return;
        }
        final View introView = binding.llOfferCompareIntro;
        final View actionsRoot = binding.includeOfferCompareActions.llOfferActionsRoot;
        final int baseStart = introView.getPaddingStart();
        final int baseEnd = introView.getPaddingEnd();

        ViewCompat.setOnApplyWindowInsetsListener(binding.llOfferCompareRoot, (v, windowInsets) -> {
            Insets sysInsets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime()
            );
            introView.setPaddingRelative(
                    baseStart + sysInsets.left,
                    UiUtils.dpToPxInt(requireContext(), 12),
                    baseEnd + sysInsets.right,
                    UiUtils.dpToPxInt(requireContext(), 8)
            );
            actionsRoot.setPaddingRelative(
                    actionsRoot.getPaddingStart(),
                    actionsRoot.getPaddingTop(),
                    actionsRoot.getPaddingEnd(),
                    sysInsets.bottom + UiUtils.dpToPxInt(requireContext(), 12)
            );
            return windowInsets;
        });

        binding.llOfferCompareRoot.post(() -> {
            if (binding != null) {
                ViewCompat.requestApplyInsets(binding.llOfferCompareRoot);
            }
        });
    }

    private void loadSavedOffers() {
        offers.clear();
        Context context = getContext();
        if (context != null) {
            offers.addAll(OfferCompareStorage.loadOffers(context));
        } else {
            offers.add(new OfferInput(1));
        }
    }

    private void saveOffersToStorage() {
        Context context = getContext();
        if (context != null) {
            OfferCompareStorage.saveOffers(context, offers);
        }
    }

    private void renderOffers() {
        if (binding == null) {
            return;
        }

        LinearLayout container = binding.llOffersContainer;
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (int i = 0; i < offers.size(); i++) {
            OfferInput offer = offers.get(i);

            if (offer.isExpanded()) {
                View expandedView = renderExpandedForm(inflater, container, offer, i);
                container.addView(expandedView);
            } else {
                View collapsedView = renderCollapsedCard(inflater, container, offer, i);
                container.addView(collapsedView);
            }
        }

        updateActionButtonsState();
    }

    private View renderCollapsedCard(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @NonNull OfferInput offer, int index) {
        View card = inflater.inflate(R.layout.item_offer_collapsed, container, false);

        TextView tvTitle = card.findViewById(R.id.tv_collapsed_offer_title);
        TextView tvDetails = card.findViewById(R.id.tv_collapsed_offer_details);
        TextView tvInHand = card.findViewById(R.id.tv_collapsed_in_hand_value);
        View btnDelete = card.findViewById(R.id.btn_delete_offer);
        View ivChevron = card.findViewById(R.id.iv_collapsed_chevron);

        tvTitle.setText("Offer " + offer.getOfferNumber());

        String details = String.format(
                Locale.US,
                "CTC: %s · Basic: %.0f%% · %s",
                CurrencyFormatter.formatInr(offer.getAnnualCtc()),
                offer.getBasicPercentage(),
                offer.getTaxRegime()
        );
        tvDetails.setText(details);

        OfferCalculationResult result = OfferCalculator.calculate(offer);
        tvInHand.setText(String.format(Locale.US, "%s/month estimated in-hand", CurrencyFormatter.formatInr(result.getMonthlyInHand())));

        btnDelete.setOnClickListener(v -> confirmDeleteOffer(index));

        View.OnClickListener expandListener = v -> {
            for (OfferInput o : offers) {
                o.setExpanded(o == offer);
            }
            renderOffers();
            saveOffersToStorage();
        };

        UiUtils.attachPressScaleFeedback(card, PRESS_SCALE);
        card.setOnClickListener(expandListener);
        if (ivChevron != null) {
            ivChevron.setOnClickListener(expandListener);
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (index > 0) {
            params.topMargin = UiUtils.dpToPxInt(requireContext(), 12);
        }
        card.setLayoutParams(params);

        return card;
    }

    private View renderExpandedForm(@NonNull LayoutInflater inflater, @NonNull ViewGroup container, @NonNull OfferInput offer, int index) {
        View form = inflater.inflate(R.layout.item_offer_expanded, container, false);

        androidx.core.widget.NestedScrollView nsvExpanded = form.findViewById(R.id.nsv_expanded_form_content);
        if (nsvExpanded != null) {
            nsvExpanded.setVerticalScrollBarEnabled(false);
            nsvExpanded.setHorizontalScrollBarEnabled(false);
        }

        TextView tvTitle = form.findViewById(R.id.tv_expanded_offer_title);
        View ivChevron = form.findViewById(R.id.iv_expanded_chevron);

        EditText etCtc = form.findViewById(R.id.et_ctc);
        EditText etVariable = form.findViewById(R.id.et_variable_pay);
        EditText etBasic = form.findViewById(R.id.et_basic_percent);
        EditText etPt = form.findViewById(R.id.et_professional_tax);
        EditText etBonus = form.findViewById(R.id.et_joining_bonus);
        EditText etBuyout = form.findViewById(R.id.et_notice_buyout);
        EditText etDeductions = form.findViewById(R.id.et_old_regime_deductions);
        View llDeductionsContainer = form.findViewById(R.id.ll_container_old_regime_deductions);

        CheckBox cbPfCap = form.findViewById(R.id.cb_pf_wage_cap);
        View flTaxRegime = form.findViewById(R.id.fl_select_tax_regime);
        TextView tvTaxRegimeValue = form.findViewById(R.id.tv_selected_tax_regime);
        TextView tvLiveInHand = form.findViewById(R.id.tv_live_monthly_in_hand);
        View btnDone = form.findViewById(R.id.btn_offer_done);

        tvTitle.setText("Offer " + offer.getOfferNumber());

        // Fill initial values
        etCtc.setText(formatNumberForInput(offer.getAnnualCtc()));
        etVariable.setText(formatNumberForInput(offer.getVariablePay()));
        etBasic.setText(formatNumberForInput(offer.getBasicPercentage()));
        etPt.setText(formatNumberForInput(offer.getProfessionalTax()));
        etBonus.setText(formatNumberForInput(offer.getJoiningBonus()));
        etBuyout.setText(formatNumberForInput(offer.getNoticeBuyout()));
        if (etDeductions != null) {
            etDeductions.setText(formatNumberForInput(offer.getOldRegimeDeductions()));
        }
        cbPfCap.setChecked(offer.isPfWageCap());
        tvTaxRegimeValue.setText(offer.getTaxRegime());

        boolean isOldRegime = "Old regime".equalsIgnoreCase(offer.getTaxRegime()) || "old".equalsIgnoreCase(offer.getTaxRegime());
        if (llDeductionsContainer != null) {
            llDeductionsContainer.setVisibility(isOldRegime ? View.VISIBLE : View.GONE);
        }

        // Update live in-hand preview
        updateLiveInHandPreview(offer, tvLiveInHand);

        // TextWatcher helper to update model live
        TextWatcher liveWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Unused
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Unused
            }

            @Override
            public void afterTextChanged(Editable s) {
                readOfferInputsFromForm(offer, etCtc, etVariable, etBasic, etPt, etBonus, etBuyout, etDeductions, cbPfCap, tvTaxRegimeValue);
                updateLiveInHandPreview(offer, tvLiveInHand);
            }
        };

        etCtc.addTextChangedListener(liveWatcher);
        etVariable.addTextChangedListener(liveWatcher);
        etBasic.addTextChangedListener(liveWatcher);
        etPt.addTextChangedListener(liveWatcher);
        etBonus.addTextChangedListener(liveWatcher);
        etBuyout.addTextChangedListener(liveWatcher);
        if (etDeductions != null) {
            etDeductions.addTextChangedListener(liveWatcher);
        }

        cbPfCap.setOnCheckedChangeListener((buttonView, isChecked) -> {
            offer.setPfWageCap(isChecked);
            updateLiveInHandPreview(offer, tvLiveInHand);
        });

        UiUtils.attachPressScaleFeedback(flTaxRegime, PRESS_SCALE);
        flTaxRegime.setOnClickListener(v -> {
            Context context = getContext();
            if (context == null) {
                return;
            }
            BottomSheetSelectionDialog.show(
                    context,
                    "Tax regime",
                    TAX_REGIME_OPTIONS,
                    offer.getTaxRegime(),
                    (i, val) -> {
                        offer.setTaxRegime(val);
                        tvTaxRegimeValue.setText(val);
                        boolean isOld = "Old regime".equalsIgnoreCase(val) || "old".equalsIgnoreCase(val);
                        if (llDeductionsContainer != null) {
                            llDeductionsContainer.setVisibility(isOld ? View.VISIBLE : View.GONE);
                        }
                        readOfferInputsFromForm(offer, etCtc, etVariable, etBasic, etPt, etBonus, etBuyout, etDeductions, cbPfCap, tvTaxRegimeValue);
                        updateLiveInHandPreview(offer, tvLiveInHand);
                    },
                    null
            );
        });

        // Upward Chevron collapse button
        if (ivChevron != null) {
            UiUtils.attachPressScaleFeedback(ivChevron, PRESS_SCALE);
            ivChevron.setOnClickListener(v -> {
                readOfferInputsFromForm(offer, etCtc, etVariable, etBasic, etPt, etBonus, etBuyout, etDeductions, cbPfCap, tvTaxRegimeValue);
                offer.setExpanded(false);
                renderOffers();
                saveOffersToStorage();
            });
        }

        // Done button
        UiUtils.attachPressScaleFeedback(btnDone, PRESS_SCALE);
        btnDone.setOnClickListener(v -> {
            readOfferInputsFromForm(offer, etCtc, etVariable, etBasic, etPt, etBonus, etBuyout, etDeductions, cbPfCap, tvTaxRegimeValue);
            offer.setExpanded(false);
            renderOffers();
            saveOffersToStorage();
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (index > 0) {
            params.topMargin = UiUtils.dpToPxInt(requireContext(), 12);
        }
        form.setLayoutParams(params);

        return form;
    }

    private static String formatNumberForInput(double value) {
        if (value == (long) value) {
            return String.format(Locale.US, "%d", (long) value);
        } else {
            return String.format(Locale.US, "%.2f", value);
        }
    }

    private static double parseDoubleOrDefault(@Nullable Editable text, double defaultVal) {
        if (text == null) {
            return defaultVal;
        }
        try {
            return Double.parseDouble(text.toString().trim());
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private void readOfferInputsFromForm(
            @NonNull OfferInput offer,
            @NonNull EditText etCtc,
            @NonNull EditText etVariable,
            @NonNull EditText etBasic,
            @NonNull EditText etPt,
            @NonNull EditText etBonus,
            @NonNull EditText etBuyout,
            @Nullable EditText etDeductions,
            @NonNull CheckBox cbPfCap,
            @NonNull TextView tvTaxRegime
    ) {
        offer.setAnnualCtc(parseDoubleOrDefault(etCtc.getText(), 1200000));
        offer.setVariablePay(parseDoubleOrDefault(etVariable.getText(), 0));
        offer.setBasicPercentage(parseDoubleOrDefault(etBasic.getText(), 40));
        offer.setProfessionalTax(parseDoubleOrDefault(etPt.getText(), 2400));
        offer.setJoiningBonus(parseDoubleOrDefault(etBonus.getText(), 0));
        offer.setNoticeBuyout(parseDoubleOrDefault(etBuyout.getText(), 0));
        if (etDeductions != null) {
            offer.setOldRegimeDeductions(parseDoubleOrDefault(etDeductions.getText(), 0));
        }
        offer.setPfWageCap(cbPfCap.isChecked());
        offer.setTaxRegime(tvTaxRegime.getText() != null ? tvTaxRegime.getText().toString() : "New regime");
    }

    private void updateLiveInHandPreview(@NonNull OfferInput offer, @NonNull TextView tvLiveInHand) {
        OfferCalculationResult res = OfferCalculator.calculate(offer);
        tvLiveInHand.setText(CurrencyFormatter.formatInr(res.getMonthlyInHand()));
    }

    private void confirmDeleteOffer(int index) {
        if (offers.size() <= 1) {
            return;
        }
        SettingsConfirmationDialog dialog = SettingsConfirmationDialog.newInstanceForDeleteOffer(() -> {
            offers.remove(index);
            for (int i = 0; i < offers.size(); i++) {
                offers.get(i).setOfferNumber(i + 1);
            }
            renderOffers();
            saveOffersToStorage();
        });
        dialog.show(getChildFragmentManager(), "delete_offer_confirmation_dialog");
    }

    private void setupActionButtons() {
        if (binding == null) {
            return;
        }
        View btnAdd = binding.includeOfferCompareActions.btnAddOffer;
        View btnCompare = binding.includeOfferCompareActions.btnViewComparison;

        UiUtils.attachPressScaleFeedback(btnAdd, PRESS_SCALE);
        UiUtils.attachPressScaleFeedback(btnCompare, PRESS_SCALE);

        btnAdd.setOnClickListener(v -> {
            if (offers.size() >= 3) {
                return;
            }
            for (OfferInput o : offers) {
                o.setExpanded(false);
            }
            OfferInput newOffer = new OfferInput(offers.size() + 1);
            newOffer.setExpanded(true);
            offers.add(newOffer);

            renderOffers();
            saveOffersToStorage();

            if (binding != null) {
                binding.nsvOfferCompareContent.post(() -> {
                    if (binding != null) {
                        binding.nsvOfferCompareContent.fullScroll(View.FOCUS_DOWN);
                    }
                });
            }
        });

        btnCompare.setOnClickListener(v -> {
            if (offers.size() < 2) {
                return;
            }
            for (OfferInput o : offers) {
                o.setExpanded(false);
            }
            renderOffers();
            saveOffersToStorage();

            List<OfferCalculationResult> results = new ArrayList<>();
            for (OfferInput input : offers) {
                results.add(OfferCalculator.calculate(input));
            }

            OfferComparisonResult comparisonResult = new OfferComparisonResult(offers, results);
            OfferComparisonBottomSheet sheet = OfferComparisonBottomSheet.newInstance(comparisonResult);
            sheet.show(getChildFragmentManager(), "offer_comparison_bottom_sheet");
        });

        updateActionButtonsState();
    }

    private void updateActionButtonsState() {
        if (binding == null) {
            return;
        }
        View btnAdd = binding.includeOfferCompareActions.btnAddOffer;
        View btnCompare = binding.includeOfferCompareActions.btnViewComparison;

        boolean canAdd = offers.size() < 3;
        btnAdd.setEnabled(canAdd);
        btnAdd.setClickable(canAdd);
        btnAdd.setAlpha(canAdd ? 1.0f : 0.4f);

        boolean canCompare = offers.size() >= 2;
        btnCompare.setEnabled(canCompare);
        btnCompare.setClickable(canCompare);
        btnCompare.setAlpha(canCompare ? 1.0f : 0.4f);
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
