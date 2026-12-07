package com.academymanager.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.academymanager.data.local.entity.BatchEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class BatchDao_Impl implements BatchDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BatchEntity> __insertionAdapterOfBatchEntity;

  private final EntityDeletionOrUpdateAdapter<BatchEntity> __updateAdapterOfBatchEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBatch;

  public BatchDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBatchEntity = new EntityInsertionAdapter<BatchEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `batches` (`id`,`academyId`,`name`,`sport`,`coachId`,`courtId`,`scheduleDays`,`scheduleStartTime`,`scheduleEndTime`,`capacity`,`feeAmount`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BatchEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getAcademyId());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getSport());
        statement.bindString(5, entity.getCoachId());
        statement.bindString(6, entity.getCourtId());
        statement.bindString(7, entity.getScheduleDays());
        statement.bindString(8, entity.getScheduleStartTime());
        statement.bindString(9, entity.getScheduleEndTime());
        statement.bindLong(10, entity.getCapacity());
        statement.bindDouble(11, entity.getFeeAmount());
      }
    };
    this.__updateAdapterOfBatchEntity = new EntityDeletionOrUpdateAdapter<BatchEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `batches` SET `id` = ?,`academyId` = ?,`name` = ?,`sport` = ?,`coachId` = ?,`courtId` = ?,`scheduleDays` = ?,`scheduleStartTime` = ?,`scheduleEndTime` = ?,`capacity` = ?,`feeAmount` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BatchEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getAcademyId());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getSport());
        statement.bindString(5, entity.getCoachId());
        statement.bindString(6, entity.getCourtId());
        statement.bindString(7, entity.getScheduleDays());
        statement.bindString(8, entity.getScheduleStartTime());
        statement.bindString(9, entity.getScheduleEndTime());
        statement.bindLong(10, entity.getCapacity());
        statement.bindDouble(11, entity.getFeeAmount());
        statement.bindString(12, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteBatch = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM batches WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertBatch(final BatchEntity batch, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBatchEntity.insert(batch);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertBatches(final List<BatchEntity> batches,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBatchEntity.insert(batches);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateBatch(final BatchEntity batch, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfBatchEntity.handle(batch);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteBatch(final String batchId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBatch.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, batchId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteBatch.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<BatchEntity>> getBatches(final String academyId) {
    final String _sql = "SELECT * FROM batches WHERE academyId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, academyId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"batches"}, new Callable<List<BatchEntity>>() {
      @Override
      @NonNull
      public List<BatchEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAcademyId = CursorUtil.getColumnIndexOrThrow(_cursor, "academyId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfSport = CursorUtil.getColumnIndexOrThrow(_cursor, "sport");
          final int _cursorIndexOfCoachId = CursorUtil.getColumnIndexOrThrow(_cursor, "coachId");
          final int _cursorIndexOfCourtId = CursorUtil.getColumnIndexOrThrow(_cursor, "courtId");
          final int _cursorIndexOfScheduleDays = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleDays");
          final int _cursorIndexOfScheduleStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleStartTime");
          final int _cursorIndexOfScheduleEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleEndTime");
          final int _cursorIndexOfCapacity = CursorUtil.getColumnIndexOrThrow(_cursor, "capacity");
          final int _cursorIndexOfFeeAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "feeAmount");
          final List<BatchEntity> _result = new ArrayList<BatchEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BatchEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAcademyId;
            _tmpAcademyId = _cursor.getString(_cursorIndexOfAcademyId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpSport;
            _tmpSport = _cursor.getString(_cursorIndexOfSport);
            final String _tmpCoachId;
            _tmpCoachId = _cursor.getString(_cursorIndexOfCoachId);
            final String _tmpCourtId;
            _tmpCourtId = _cursor.getString(_cursorIndexOfCourtId);
            final String _tmpScheduleDays;
            _tmpScheduleDays = _cursor.getString(_cursorIndexOfScheduleDays);
            final String _tmpScheduleStartTime;
            _tmpScheduleStartTime = _cursor.getString(_cursorIndexOfScheduleStartTime);
            final String _tmpScheduleEndTime;
            _tmpScheduleEndTime = _cursor.getString(_cursorIndexOfScheduleEndTime);
            final int _tmpCapacity;
            _tmpCapacity = _cursor.getInt(_cursorIndexOfCapacity);
            final double _tmpFeeAmount;
            _tmpFeeAmount = _cursor.getDouble(_cursorIndexOfFeeAmount);
            _item = new BatchEntity(_tmpId,_tmpAcademyId,_tmpName,_tmpSport,_tmpCoachId,_tmpCourtId,_tmpScheduleDays,_tmpScheduleStartTime,_tmpScheduleEndTime,_tmpCapacity,_tmpFeeAmount);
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

  @Override
  public Object getBatch(final String batchId,
      final Continuation<? super BatchEntity> $completion) {
    final String _sql = "SELECT * FROM batches WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, batchId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BatchEntity>() {
      @Override
      @Nullable
      public BatchEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAcademyId = CursorUtil.getColumnIndexOrThrow(_cursor, "academyId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfSport = CursorUtil.getColumnIndexOrThrow(_cursor, "sport");
          final int _cursorIndexOfCoachId = CursorUtil.getColumnIndexOrThrow(_cursor, "coachId");
          final int _cursorIndexOfCourtId = CursorUtil.getColumnIndexOrThrow(_cursor, "courtId");
          final int _cursorIndexOfScheduleDays = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleDays");
          final int _cursorIndexOfScheduleStartTime = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleStartTime");
          final int _cursorIndexOfScheduleEndTime = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduleEndTime");
          final int _cursorIndexOfCapacity = CursorUtil.getColumnIndexOrThrow(_cursor, "capacity");
          final int _cursorIndexOfFeeAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "feeAmount");
          final BatchEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAcademyId;
            _tmpAcademyId = _cursor.getString(_cursorIndexOfAcademyId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpSport;
            _tmpSport = _cursor.getString(_cursorIndexOfSport);
            final String _tmpCoachId;
            _tmpCoachId = _cursor.getString(_cursorIndexOfCoachId);
            final String _tmpCourtId;
            _tmpCourtId = _cursor.getString(_cursorIndexOfCourtId);
            final String _tmpScheduleDays;
            _tmpScheduleDays = _cursor.getString(_cursorIndexOfScheduleDays);
            final String _tmpScheduleStartTime;
            _tmpScheduleStartTime = _cursor.getString(_cursorIndexOfScheduleStartTime);
            final String _tmpScheduleEndTime;
            _tmpScheduleEndTime = _cursor.getString(_cursorIndexOfScheduleEndTime);
            final int _tmpCapacity;
            _tmpCapacity = _cursor.getInt(_cursorIndexOfCapacity);
            final double _tmpFeeAmount;
            _tmpFeeAmount = _cursor.getDouble(_cursorIndexOfFeeAmount);
            _result = new BatchEntity(_tmpId,_tmpAcademyId,_tmpName,_tmpSport,_tmpCoachId,_tmpCourtId,_tmpScheduleDays,_tmpScheduleStartTime,_tmpScheduleEndTime,_tmpCapacity,_tmpFeeAmount);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
