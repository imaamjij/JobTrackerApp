package com.jobtraker.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.jobtraker.model.JobApplication;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {JobApplication.class}, version = 1, exportSchema = false)
public abstract class JobDatabase extends RoomDatabase {
    private static volatile JobDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public abstract JobDao jobDao();

    public static JobDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (JobDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    JobDatabase.class, "job_database")
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
