package com.jobtraker.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.jobtraker.model.JobApplication;

import java.util.List;

@Dao
public interface JobDao {
    @Query("SELECT * FROM job_applications ORDER BY dateApplied DESC")
    LiveData<List<JobApplication>> getAllJobs();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(JobApplication jobApplication);

    @Update
    int update(JobApplication jobApplication);

    @Delete
    int delete(JobApplication jobApplication);
}
