package com.jobtraker.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.jobtraker.model.JobApplication;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class JobDao_Impl implements JobDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<JobApplication> __insertionAdapterOfJobApplication;

  private final EntityDeletionOrUpdateAdapter<JobApplication> __deletionAdapterOfJobApplication;

  private final EntityDeletionOrUpdateAdapter<JobApplication> __updateAdapterOfJobApplication;

  public JobDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfJobApplication = new EntityInsertionAdapter<JobApplication>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `job_applications` (`id`,`jobTitle`,`companyName`,`dateApplied`,`status`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final JobApplication entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getJobTitle() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getJobTitle());
        }
        if (entity.getCompanyName() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getCompanyName());
        }
        if (entity.getDateApplied() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getDateApplied());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getStatus());
        }
      }
    };
    this.__deletionAdapterOfJobApplication = new EntityDeletionOrUpdateAdapter<JobApplication>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `job_applications` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final JobApplication entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfJobApplication = new EntityDeletionOrUpdateAdapter<JobApplication>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `job_applications` SET `id` = ?,`jobTitle` = ?,`companyName` = ?,`dateApplied` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final JobApplication entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getJobTitle() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getJobTitle());
        }
        if (entity.getCompanyName() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getCompanyName());
        }
        if (entity.getDateApplied() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getDateApplied());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getStatus());
        }
        statement.bindLong(6, entity.getId());
      }
    };
  }

  @Override
  public long insert(final JobApplication jobApplication) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfJobApplication.insertAndReturnId(jobApplication);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int delete(final JobApplication jobApplication) {
    __db.assertNotSuspendingTransaction();
    int _total = 0;
    __db.beginTransaction();
    try {
      _total += __deletionAdapterOfJobApplication.handle(jobApplication);
      __db.setTransactionSuccessful();
      return _total;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int update(final JobApplication jobApplication) {
    __db.assertNotSuspendingTransaction();
    int _total = 0;
    __db.beginTransaction();
    try {
      _total += __updateAdapterOfJobApplication.handle(jobApplication);
      __db.setTransactionSuccessful();
      return _total;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<JobApplication>> getAllJobs() {
    final String _sql = "SELECT * FROM job_applications ORDER BY dateApplied DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"job_applications"}, false, new Callable<List<JobApplication>>() {
      @Override
      @Nullable
      public List<JobApplication> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfJobTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "jobTitle");
          final int _cursorIndexOfCompanyName = CursorUtil.getColumnIndexOrThrow(_cursor, "companyName");
          final int _cursorIndexOfDateApplied = CursorUtil.getColumnIndexOrThrow(_cursor, "dateApplied");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<JobApplication> _result = new ArrayList<JobApplication>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final JobApplication _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpJobTitle;
            if (_cursor.isNull(_cursorIndexOfJobTitle)) {
              _tmpJobTitle = null;
            } else {
              _tmpJobTitle = _cursor.getString(_cursorIndexOfJobTitle);
            }
            final String _tmpCompanyName;
            if (_cursor.isNull(_cursorIndexOfCompanyName)) {
              _tmpCompanyName = null;
            } else {
              _tmpCompanyName = _cursor.getString(_cursorIndexOfCompanyName);
            }
            final String _tmpDateApplied;
            if (_cursor.isNull(_cursorIndexOfDateApplied)) {
              _tmpDateApplied = null;
            } else {
              _tmpDateApplied = _cursor.getString(_cursorIndexOfDateApplied);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            _item = new JobApplication(_tmpId,_tmpJobTitle,_tmpCompanyName,_tmpDateApplied,_tmpStatus);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
