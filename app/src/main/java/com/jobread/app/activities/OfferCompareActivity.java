package com.jobread.app.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.jobread.app.*;
import com.jobread.app.database.entities.OfferEntity;
import com.jobread.app.databinding.ActivityOfferCompareBinding;
import com.jobread.app.di.ViewModelFactory;
import com.jobread.app.utils.PreferenceManager;
import com.jobread.app.viewmodels.OfferCompareViewModel;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;
import javax.inject.Inject;

public class OfferCompareActivity extends AppCompatActivity {

    private ActivityOfferCompareBinding mBinding;
    private OfferCompareViewModel mViewModel;
    private final NumberFormat mCurrencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

    @Inject ViewModelFactory mViewModelFactory;
    @Inject PreferenceManager mPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((JobReadApplication) getApplication()).getAppComponent().inject(this);
        mBinding = ActivityOfferCompareBinding.inflate(getLayoutInflater());
        setContentView(mBinding.getRoot());

        setSupportActionBar(mBinding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Offer Comparison");
        }

        mViewModel = new ViewModelProvider(this, mViewModelFactory).get(OfferCompareViewModel.class);
        setupObservers();
        setupClickListeners();
        mViewModel.loadOffers();
    }

    private void setupObservers() {
        mViewModel.getOffers().observe(this, offers -> {
            if (offers == null) return;
            mBinding.progressBar.setVisibility(View.GONE);
            if (offers.isEmpty()) {
                mBinding.tvNoOffers.setVisibility(View.VISIBLE);
                mBinding.scrollOffers.setVisibility(View.GONE);
            } else {
                mBinding.tvNoOffers.setVisibility(View.GONE);
                mBinding.scrollOffers.setVisibility(View.VISIBLE);
                renderOffers(offers);
            }
        });
        mViewModel.getLoading().observe(this, loading ->
            mBinding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE));
        mViewModel.getError().observe(this, err -> {
            if (err != null) Snackbar.make(mBinding.getRoot(), err, Snackbar.LENGTH_SHORT).show();
        });
        mViewModel.getSaveSuccess().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Snackbar.make(mBinding.getRoot(), "Offer added!", Snackbar.LENGTH_SHORT).show();
                mViewModel.loadOffers();
            }
        });
    }

    private void renderOffers(List<OfferEntity> offers) {
        mBinding.offersContainer.removeAllViews();
        for (OfferEntity offer : offers) {
            View card = getLayoutInflater().inflate(R.layout.item_offer_card, mBinding.offersContainer, false);

            ((TextView) card.findViewById(R.id.tv_offer_company)).setText(offer.getCompanyName());
            ((TextView) card.findViewById(R.id.tv_offer_role)).setText(offer.getRole());
            ((TextView) card.findViewById(R.id.tv_offer_base)).setText(mCurrencyFormat.format(offer.getBaseSalary()));
            ((TextView) card.findViewById(R.id.tv_offer_bonus)).setText(String.format("%.0f%%", offer.getBonusPercent()));
            ((TextView) card.findViewById(R.id.tv_offer_equity)).setText(mCurrencyFormat.format(offer.getEquityValue()));
            ((TextView) card.findViewById(R.id.tv_offer_total)).setText(mCurrencyFormat.format(offer.getTotalAnnualComp()));
            ((TextView) card.findViewById(R.id.tv_offer_pto)).setText(
                offer.getPtoDays() >= 999 ? "Unlimited" : offer.getPtoDays() + " days");
            ((TextView) card.findViewById(R.id.tv_offer_remote)).setText(offer.getRemoteDays() + " days/week");

            double adjusted = mViewModel.getCostAdjustedSalary(offer);
            String colIndex = mViewModel.getCityColIndex(offer.getCity() != null ? offer.getCity() : "");
            ((TextView) card.findViewById(R.id.tv_offer_adjusted)).setText(
                mCurrencyFormat.format(adjusted) + " (COL: " + colIndex + ")");

            card.findViewById(R.id.btn_delete_offer).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                    .setTitle("Remove Offer")
                    .setMessage("Remove " + offer.getCompanyName() + " offer?")
                    .setPositiveButton("Remove", (d, w) -> mViewModel.deleteOffer(offer))
                    .setNegativeButton("Cancel", null).show());

            mBinding.offersContainer.addView(card);
        }

        // Best offer highlight
        if (!offers.isEmpty()) {
            OfferEntity best = offers.stream()
                .max((a, b) -> Double.compare(mViewModel.getCostAdjustedSalary(a), mViewModel.getCostAdjustedSalary(b)))
                .orElse(offers.get(0));
            mBinding.tvBestOffer.setVisibility(View.VISIBLE);
            mBinding.tvBestOffer.setText("🏆 Best adjusted comp: " + best.getCompanyName() +
                " (" + mCurrencyFormat.format(mViewModel.getCostAdjustedSalary(best)) + "/yr adjusted)");
        }
    }

    private void setupClickListeners() {
        mBinding.btnAddOffer.setOnClickListener(v -> showAddOfferDialog());
    }

    private void showAddOfferDialog() {
        View v = getLayoutInflater().inflate(R.layout.dialog_add_offer, null);
        EditText etCompany = v.findViewById(R.id.et_company);
        EditText etRole = v.findViewById(R.id.et_role);
        EditText etBase = v.findViewById(R.id.et_base_salary);
        EditText etBonus = v.findViewById(R.id.et_bonus_percent);
        EditText etEquity = v.findViewById(R.id.et_equity);
        EditText etSigning = v.findViewById(R.id.et_signing_bonus);
        EditText etPto = v.findViewById(R.id.et_pto);
        EditText etCity = v.findViewById(R.id.et_city);
        EditText etRemote = v.findViewById(R.id.et_remote_days);

        new MaterialAlertDialogBuilder(this)
            .setTitle("Add Offer")
            .setView(v)
            .setPositiveButton("Add", (d, w) -> {
                if (etCompany.getText().toString().trim().isEmpty() ||
                    etBase.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "Company and base salary required", Toast.LENGTH_SHORT).show();
                    return;
                }
                String userId = mPrefs.getUserId();
                OfferEntity offer = OfferEntity.create(
                    etCompany.getText().toString().trim(),
                    etRole.getText().toString().trim(),
                    parseDouble(etBase.getText().toString()), userId);
                offer.setBonusPercent(parseDouble(etBonus.getText().toString()));
                offer.setEquityValue(parseDouble(etEquity.getText().toString()));
                offer.setSigningBonus(parseDouble(etSigning.getText().toString()));
                offer.setPtoDays(parseInt(etPto.getText().toString(), 15));
                offer.setCity(etCity.getText().toString());
                offer.setRemoteDays(parseInt(etRemote.getText().toString(), 0));
                mViewModel.saveOffer(offer);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private double parseDouble(String s) { try { return Double.parseDouble(s.replace(",", "")); } catch (Exception e) { return 0; } }
    private int parseInt(String s, int def) { try { return Integer.parseInt(s); } catch (Exception e) { return def; } }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
