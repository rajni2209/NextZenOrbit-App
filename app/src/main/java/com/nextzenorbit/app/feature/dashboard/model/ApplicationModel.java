package com.nextzenorbit.app.feature.dashboard.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * In-memory model representing a candidate's job application entry.
 */
public class ApplicationModel {

    @NonNull
    private final String id;
    @NonNull
    private final String company;
    @NonNull
    private final String position;
    @NonNull
    private String status; // "Applied", "Screening", "Interview", "Offer"
    @NonNull
    private final String appliedDate;
    @Nullable
    private final String jobUrl;
    @Nullable
    private final String followUpDate;
    @Nullable
    private final String notes;

    public ApplicationModel(
            @NonNull String id,
            @NonNull String company,
            @NonNull String position,
            @NonNull String status,
            @NonNull String appliedDate,
            @Nullable String jobUrl,
            @Nullable String followUpDate,
            @Nullable String notes
    ) {
        this.id = id;
        this.company = company;
        this.position = position;
        this.status = status;
        this.appliedDate = appliedDate;
        this.jobUrl = jobUrl;
        this.followUpDate = followUpDate;
        this.notes = notes;
    }

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getCompany() {
        return company;
    }

    @NonNull
    public String getPosition() {
        return position;
    }

    @NonNull
    public String getStatus() {
        return status;
    }

    public void setStatus(@NonNull String status) {
        this.status = status;
    }

    @NonNull
    public String getAppliedDate() {
        return appliedDate;
    }

    @Nullable
    public String getJobUrl() {
        return jobUrl;
    }

    @Nullable
    public String getFollowUpDate() {
        return followUpDate;
    }

    @Nullable
    public String getNotes() {
        return notes;
    }
}
