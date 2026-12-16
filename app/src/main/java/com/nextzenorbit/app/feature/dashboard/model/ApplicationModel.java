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
    private String company;
    @NonNull
    private String position;
    @NonNull
    private String status; // "Applied", "Screening", "Interview", "Offer"
    @NonNull
    private String appliedDate;
    @Nullable
    private String jobUrl;
    @Nullable
    private String followUpDate;
    @Nullable
    private String notes;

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

    public void setCompany(@NonNull String company) {
        this.company = company;
    }

    @NonNull
    public String getPosition() {
        return position;
    }

    public void setPosition(@NonNull String position) {
        this.position = position;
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

    public void setAppliedDate(@NonNull String appliedDate) {
        this.appliedDate = appliedDate;
    }

    @Nullable
    public String getJobUrl() {
        return jobUrl;
    }

    public void setJobUrl(@Nullable String jobUrl) {
        this.jobUrl = jobUrl;
    }

    @Nullable
    public String getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(@Nullable String followUpDate) {
        this.followUpDate = followUpDate;
    }

    @Nullable
    public String getNotes() {
        return notes;
    }

    public void setNotes(@Nullable String notes) {
        this.notes = notes;
    }
}
