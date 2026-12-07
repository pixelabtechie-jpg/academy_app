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
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.academymanager.data.local.entity.FeeInvoiceEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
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
public final class FeeInvoiceDao_Impl implements FeeInvoiceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FeeInvoiceEntity> __insertionAdapterOfFeeInvoiceEntity;

  private final EntityDeletionOrUpdateAdapter<FeeInvoiceEntity> __updateAdapterOfFeeInvoiceEntity;

  public FeeInvoiceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFeeInvoiceEntity = new EntityInsertionAdapter<FeeInvoiceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `fee_invoices` (`id`,`academyId`,`studentId`,`amount`,`dueDate`,`status`,`paidAt`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FeeInvoiceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getAcademyId());
        statement.bindString(3, entity.getStudentId());
        statement.bindDouble(4, entity.getAmount());
        statement.bindLong(5, entity.getDueDate());
        statement.bindString(6, entity.getStatus());
        if (entity.getPaidAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getPaidAt());
        }
      }
    };
    this.__updateAdapterOfFeeInvoiceEntity = new EntityDeletionOrUpdateAdapter<FeeInvoiceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `fee_invoices` SET `id` = ?,`academyId` = ?,`studentId` = ?,`amount` = ?,`dueDate` = ?,`status` = ?,`paidAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FeeInvoiceEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getAcademyId());
        statement.bindString(3, entity.getStudentId());
        statement.bindDouble(4, entity.getAmount());
        statement.bindLong(5, entity.getDueDate());
        statement.bindString(6, entity.getStatus());
        if (entity.getPaidAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getPaidAt());
        }
        statement.bindString(8, entity.getId());
      }
    };
  }

  @Override
  public Object insertFeeInvoice(final FeeInvoiceEntity invoice,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfFeeInvoiceEntity.insert(invoice);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertFeeInvoices(final List<FeeInvoiceEntity> invoices,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfFeeInvoiceEntity.insert(invoices);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFeeInvoice(final FeeInvoiceEntity invoice,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFeeInvoiceEntity.handle(invoice);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FeeInvoiceEntity>> getFeeInvoices(final String academyId) {
    final String _sql = "SELECT * FROM fee_invoices WHERE academyId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, academyId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fee_invoices"}, new Callable<List<FeeInvoiceEntity>>() {
      @Override
      @NonNull
      public List<FeeInvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAcademyId = CursorUtil.getColumnIndexOrThrow(_cursor, "academyId");
          final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidAt = CursorUtil.getColumnIndexOrThrow(_cursor, "paidAt");
          final List<FeeInvoiceEntity> _result = new ArrayList<FeeInvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FeeInvoiceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAcademyId;
            _tmpAcademyId = _cursor.getString(_cursorIndexOfAcademyId);
            final String _tmpStudentId;
            _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final Long _tmpPaidAt;
            if (_cursor.isNull(_cursorIndexOfPaidAt)) {
              _tmpPaidAt = null;
            } else {
              _tmpPaidAt = _cursor.getLong(_cursorIndexOfPaidAt);
            }
            _item = new FeeInvoiceEntity(_tmpId,_tmpAcademyId,_tmpStudentId,_tmpAmount,_tmpDueDate,_tmpStatus,_tmpPaidAt);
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
  public Flow<List<FeeInvoiceEntity>> getFeeInvoicesByStudent(final String studentId) {
    final String _sql = "SELECT * FROM fee_invoices WHERE studentId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, studentId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fee_invoices"}, new Callable<List<FeeInvoiceEntity>>() {
      @Override
      @NonNull
      public List<FeeInvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAcademyId = CursorUtil.getColumnIndexOrThrow(_cursor, "academyId");
          final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidAt = CursorUtil.getColumnIndexOrThrow(_cursor, "paidAt");
          final List<FeeInvoiceEntity> _result = new ArrayList<FeeInvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FeeInvoiceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAcademyId;
            _tmpAcademyId = _cursor.getString(_cursorIndexOfAcademyId);
            final String _tmpStudentId;
            _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final Long _tmpPaidAt;
            if (_cursor.isNull(_cursorIndexOfPaidAt)) {
              _tmpPaidAt = null;
            } else {
              _tmpPaidAt = _cursor.getLong(_cursorIndexOfPaidAt);
            }
            _item = new FeeInvoiceEntity(_tmpId,_tmpAcademyId,_tmpStudentId,_tmpAmount,_tmpDueDate,_tmpStatus,_tmpPaidAt);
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
  public Flow<List<FeeInvoiceEntity>> getFeeInvoicesByStatus(final String academyId,
      final String status) {
    final String _sql = "SELECT * FROM fee_invoices WHERE academyId = ? AND status = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, academyId);
    _argIndex = 2;
    _statement.bindString(_argIndex, status);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"fee_invoices"}, new Callable<List<FeeInvoiceEntity>>() {
      @Override
      @NonNull
      public List<FeeInvoiceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAcademyId = CursorUtil.getColumnIndexOrThrow(_cursor, "academyId");
          final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidAt = CursorUtil.getColumnIndexOrThrow(_cursor, "paidAt");
          final List<FeeInvoiceEntity> _result = new ArrayList<FeeInvoiceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FeeInvoiceEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAcademyId;
            _tmpAcademyId = _cursor.getString(_cursorIndexOfAcademyId);
            final String _tmpStudentId;
            _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final Long _tmpPaidAt;
            if (_cursor.isNull(_cursorIndexOfPaidAt)) {
              _tmpPaidAt = null;
            } else {
              _tmpPaidAt = _cursor.getLong(_cursorIndexOfPaidAt);
            }
            _item = new FeeInvoiceEntity(_tmpId,_tmpAcademyId,_tmpStudentId,_tmpAmount,_tmpDueDate,_tmpStatus,_tmpPaidAt);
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
  public Object getFeeInvoice(final String feeId,
      final Continuation<? super FeeInvoiceEntity> $completion) {
    final String _sql = "SELECT * FROM fee_invoices WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, feeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FeeInvoiceEntity>() {
      @Override
      @Nullable
      public FeeInvoiceEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAcademyId = CursorUtil.getColumnIndexOrThrow(_cursor, "academyId");
          final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPaidAt = CursorUtil.getColumnIndexOrThrow(_cursor, "paidAt");
          final FeeInvoiceEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAcademyId;
            _tmpAcademyId = _cursor.getString(_cursorIndexOfAcademyId);
            final String _tmpStudentId;
            _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final long _tmpDueDate;
            _tmpDueDate = _cursor.getLong(_cursorIndexOfDueDate);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final Long _tmpPaidAt;
            if (_cursor.isNull(_cursorIndexOfPaidAt)) {
              _tmpPaidAt = null;
            } else {
              _tmpPaidAt = _cursor.getLong(_cursorIndexOfPaidAt);
            }
            _result = new FeeInvoiceEntity(_tmpId,_tmpAcademyId,_tmpStudentId,_tmpAmount,_tmpDueDate,_tmpStatus,_tmpPaidAt);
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
