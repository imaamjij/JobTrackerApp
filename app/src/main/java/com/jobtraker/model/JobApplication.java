package com.jobtraker.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "job_applications")
public class JobApplication {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String jobTitle;

    @NonNull
    private String companyName;

    @NonNull
    private String dateApplied;

    @NonNull
    private String status;

    public JobApplication(int id, @NonNull String jobTitle, @NonNull String companyName,
                          @NonNull String dateApplied, @NonNull String status) {
        this.id = id;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.dateApplied = dateApplied;
        this.status = status;
    }

    @Ignore
    public JobApplication(@NonNull String jobTitle, @NonNull String companyName,
                          @NonNull String dateApplied, @NonNull String status) {
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.dateApplied = dateApplied;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @NonNull
    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(@NonNull String jobTitle) {
        this.jobTitle = jobTitle;
    }

    @NonNull
    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(@NonNull String companyName) {
        this.companyName = companyName;
    }

    @NonNull
    public String getDateApplied() {
        return dateApplied;
    }

    public void setDateApplied(@NonNull String dateApplied) {
        this.dateApplied = dateApplied;
    }

    @NonNull
    public String getStatus() {
        return status;
    }

    public void setStatus(@NonNull String status) {
        this.status = status;
    }
}
