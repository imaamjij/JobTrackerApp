package com.jobtraker.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.jobtraker.database.JobDao;
import com.jobtraker.database.JobDatabase;
import com.jobtraker.model.JobApplication;

import java.util.List;

public class JobRepository {
    private final JobDao jobDao;
    private final LiveData<List<JobApplication>> allJobs;

    public JobRepository(Application application) {
        JobDatabase database = JobDatabase.getInstance(application);
        jobDao = database.jobDao();
        allJobs = jobDao.getAllJobs();
    }

    public LiveData<List<JobApplication>> getAllJobs() {
        return allJobs;
    }

    public void insert(JobApplication jobApplication) {
        JobDatabase.databaseWriteExecutor.execute(() -> jobDao.insert(jobApplication));
    }

    public void update(JobApplication jobApplication) {
        JobDatabase.databaseWriteExecutor.execute(() -> jobDao.update(jobApplication));
    }

    public void delete(JobApplication jobApplication) {
        JobDatabase.databaseWriteExecutor.execute(() -> jobDao.delete(jobApplication));
    }
}
