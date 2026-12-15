package com.nextzenorbit.app.feature.dashboard.ui;

import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nextzenorbit.app.databinding.ItemApplicationBinding;
import com.nextzenorbit.app.feature.dashboard.model.ApplicationModel;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying job application rows in the Application Tracker.
 */
public class ApplicationsAdapter extends RecyclerView.Adapter<ApplicationsAdapter.ApplicationViewHolder> {

    private final List<ApplicationModel> items = new ArrayList<>();

    public void setItems(@NonNull List<ApplicationModel> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public ApplicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemApplicationBinding binding = ItemApplicationBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ApplicationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplicationViewHolder holder, int position) {
        ApplicationModel item = items.get(position);
        holder.bind(item);
    }

    static class ApplicationViewHolder extends RecyclerView.ViewHolder {

        private final ItemApplicationBinding binding;

        ApplicationViewHolder(@NonNull ItemApplicationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull ApplicationModel item) {
            binding.tvAppCompany.setText(item.getCompany());
            binding.tvAppPosition.setText(item.getPosition());
            binding.tvMetaDateValue.setText(item.getAppliedDate());

            // Job Link
            if (!TextUtils.isEmpty(item.getJobUrl())) {
                binding.llMetaLink.setVisibility(View.VISIBLE);
                binding.divMeta1.setVisibility(View.VISIBLE);
                binding.llMetaLink.setOnClickListener(v -> {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(item.getJobUrl()));
                        v.getContext().startActivity(intent);
                    } catch (Exception ignored) {
                        // Ignore
                    }
                });
            } else {
                binding.llMetaLink.setVisibility(View.GONE);
                binding.divMeta1.setVisibility(View.GONE);
            }

            // Follow-up Date
            if (!TextUtils.isEmpty(item.getFollowUpDate())) {
                binding.llMetaFollowup.setVisibility(View.VISIBLE);
                binding.divMeta2.setVisibility(View.VISIBLE);
                binding.tvMetaFollowupValue.setText("Follow-up: " + item.getFollowUpDate());
            } else {
                binding.llMetaFollowup.setVisibility(View.GONE);
                binding.divMeta2.setVisibility(View.GONE);
            }
        }
    }
}
