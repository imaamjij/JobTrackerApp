package com.jobtraker.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.jobtraker.model.JobApplication;
import com.jobtraker.repository.JobRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class JobViewModel extends AndroidViewModel {
    private final JobRepository repository;
    private final LiveData<List<JobApplication>> allJobs;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> statusFilter = new MutableLiveData<>("All");
    private final MutableLiveData<String> sortOption = new MutableLiveData<>("Date (Newest)");
    private final MediatorLiveData<List<JobApplication>> visibleJobs = new MediatorLiveData<>();

    public JobViewModel(@NonNull Application application) {
        super(application);
        repository = new JobRepository(application);
        allJobs = repository.getAllJobs();
        visibleJobs.addSource(allJobs, jobs -> applyFilters());
        visibleJobs.addSource(searchQuery, query -> applyFilters());
        visibleJobs.addSource(statusFilter, filter -> applyFilters());
        visibleJobs.addSource(sortOption, option -> applyFilters());
    }

    public LiveData<List<JobApplication>> getAllJobs() {
        return allJobs;
    }

    public LiveData<List<JobApplication>> getVisibleJobs() {
        return visibleJobs;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query == null ? "" : query);
    }

    public void setStatusFilter(String filter) {
        statusFilter.setValue(filter == null ? "All" : filter);
    }

    public void setSortOption(String option) {
        sortOption.setValue(option == null ? "Date (Newest)" : option);
    }

    public void insert(JobApplication jobApplication) {
        repository.insert(jobApplication);
    }

    public void update(JobApplication jobApplication) {
        repository.update(jobApplication);
    }

    public void delete(JobApplication jobApplication) {
        repository.delete(jobApplication);
    }

    private void applyFilters() {
        List<JobApplication> source = allJobs.getValue();
        List<JobApplication> result = new ArrayList<>();
        String query = normalize(searchQuery.getValue());
        String status = statusFilter.getValue() == null ? "All" : statusFilter.getValue();

        if (source != null) {
            for (JobApplication job : source) {
                if (!matchesStatus(job, status)) {
                    continue;
                }
                if (!matchesQuery(job, query)) {
                    continue;
                }
                result.add(job);
            }
        }

        Collections.sort(result, getComparator(sortOption.getValue()));
        visibleJobs.setValue(result);
    }

    private boolean matchesStatus(JobApplication job, String status) {
        if (status == null || status.equals("All")) {
            return true;
        }
        String jobStatus = job.getStatus() == null ? "" : job.getStatus();
        return jobStatus.equals(status);
    }

    private boolean matchesQuery(JobApplication job, String query) {
        if (query.isEmpty()) {
            return true;
        }
        String title = normalize(job.getJobTitle());
        String company = normalize(job.getCompanyName());
        return title.contains(query) || company.contains(query);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }

    private Comparator<JobApplication> getComparator(String option) {
        String sort = option == null ? "Date (Newest)" : option;
        switch (sort) {
            case "Date (Oldest)":
                return Comparator.comparing(this::safeDate);
            case "Company (A-Z)":
                return Comparator.comparing(job -> safeText(job.getCompanyName()), String.CASE_INSENSITIVE_ORDER);
            case "Company (Z-A)":
                return (a, b) -> safeText(b.getCompanyName()).compareToIgnoreCase(safeText(a.getCompanyName()));
            case "Date (Newest)":
            default:
                return (a, b) -> safeDate(b).compareTo(safeDate(a));
        }
    }

    private String safeDate(JobApplication job) {
        return safeText(job.getDateApplied());
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }
}
