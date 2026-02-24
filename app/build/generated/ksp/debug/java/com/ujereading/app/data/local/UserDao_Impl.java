package com.ujereading.app.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UserDao_Impl implements UserDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserEntity> __insertionAdapterOfUserEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  private final SharedSQLiteStatement __preparedStmtOfUpdateBalance;

  private final SharedSQLiteStatement __preparedStmtOfUpdateReadingTime;

  public UserDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserEntity = new EntityInsertionAdapter<UserEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `users` (`id`,`name`,`email`,`avatarUrl`,`bio`,`isCreator`,`isAdmin`,`creatorType`,`certificationStatus`,`coinBalance`,`currentStreak`,`readingTimeMinutes`,`booksRead`,`weeklyReadingMinutes`,`weeklyBooksRead`,`longestStreak`,`rank`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getEmail());
        if (entity.getAvatarUrl() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getAvatarUrl());
        }
        if (entity.getBio() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getBio());
        }
        final int _tmp = entity.isCreator() ? 1 : 0;
        statement.bindLong(6, _tmp);
        final int _tmp_1 = entity.isAdmin() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        if (entity.getCreatorType() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getCreatorType());
        }
        if (entity.getCertificationStatus() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getCertificationStatus());
        }
        statement.bindLong(10, entity.getCoinBalance());
        statement.bindLong(11, entity.getCurrentStreak());
        statement.bindLong(12, entity.getReadingTimeMinutes());
        statement.bindLong(13, entity.getBooksRead());
        statement.bindLong(14, entity.getWeeklyReadingMinutes());
        statement.bindLong(15, entity.getWeeklyBooksRead());
        statement.bindLong(16, entity.getLongestStreak());
        statement.bindString(17, entity.getRank());
        statement.bindString(18, entity.getCreatedAt());
        statement.bindLong(19, entity.getUpdatedAt());
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM users";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateBalance = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE users SET coinBalance = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateReadingTime = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE users SET readingTimeMinutes = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertUser(final UserEntity user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserEntity.insert(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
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
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateBalance(final String userId, final int coins,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateBalance.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, coins);
        _argIndex = 2;
        _stmt.bindString(_argIndex, userId);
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
          __preparedStmtOfUpdateBalance.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateReadingTime(final String userId, final int min,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateReadingTime.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, min);
        _argIndex = 2;
        _stmt.bindString(_argIndex, userId);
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
          __preparedStmtOfUpdateReadingTime.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<UserEntity> getUser(final String userId) {
    final String _sql = "SELECT * FROM users WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<UserEntity>() {
      @Override
      @Nullable
      public UserEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatarUrl");
          final int _cursorIndexOfBio = CursorUtil.getColumnIndexOrThrow(_cursor, "bio");
          final int _cursorIndexOfIsCreator = CursorUtil.getColumnIndexOrThrow(_cursor, "isCreator");
          final int _cursorIndexOfIsAdmin = CursorUtil.getColumnIndexOrThrow(_cursor, "isAdmin");
          final int _cursorIndexOfCreatorType = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorType");
          final int _cursorIndexOfCertificationStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "certificationStatus");
          final int _cursorIndexOfCoinBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "coinBalance");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfReadingTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "readingTimeMinutes");
          final int _cursorIndexOfBooksRead = CursorUtil.getColumnIndexOrThrow(_cursor, "booksRead");
          final int _cursorIndexOfWeeklyReadingMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "weeklyReadingMinutes");
          final int _cursorIndexOfWeeklyBooksRead = CursorUtil.getColumnIndexOrThrow(_cursor, "weeklyBooksRead");
          final int _cursorIndexOfLongestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "longestStreak");
          final int _cursorIndexOfRank = CursorUtil.getColumnIndexOrThrow(_cursor, "rank");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final UserEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpBio;
            if (_cursor.isNull(_cursorIndexOfBio)) {
              _tmpBio = null;
            } else {
              _tmpBio = _cursor.getString(_cursorIndexOfBio);
            }
            final boolean _tmpIsCreator;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCreator);
            _tmpIsCreator = _tmp != 0;
            final boolean _tmpIsAdmin;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAdmin);
            _tmpIsAdmin = _tmp_1 != 0;
            final String _tmpCreatorType;
            if (_cursor.isNull(_cursorIndexOfCreatorType)) {
              _tmpCreatorType = null;
            } else {
              _tmpCreatorType = _cursor.getString(_cursorIndexOfCreatorType);
            }
            final String _tmpCertificationStatus;
            if (_cursor.isNull(_cursorIndexOfCertificationStatus)) {
              _tmpCertificationStatus = null;
            } else {
              _tmpCertificationStatus = _cursor.getString(_cursorIndexOfCertificationStatus);
            }
            final int _tmpCoinBalance;
            _tmpCoinBalance = _cursor.getInt(_cursorIndexOfCoinBalance);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpReadingTimeMinutes;
            _tmpReadingTimeMinutes = _cursor.getInt(_cursorIndexOfReadingTimeMinutes);
            final int _tmpBooksRead;
            _tmpBooksRead = _cursor.getInt(_cursorIndexOfBooksRead);
            final int _tmpWeeklyReadingMinutes;
            _tmpWeeklyReadingMinutes = _cursor.getInt(_cursorIndexOfWeeklyReadingMinutes);
            final int _tmpWeeklyBooksRead;
            _tmpWeeklyBooksRead = _cursor.getInt(_cursorIndexOfWeeklyBooksRead);
            final int _tmpLongestStreak;
            _tmpLongestStreak = _cursor.getInt(_cursorIndexOfLongestStreak);
            final String _tmpRank;
            _tmpRank = _cursor.getString(_cursorIndexOfRank);
            final String _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new UserEntity(_tmpId,_tmpName,_tmpEmail,_tmpAvatarUrl,_tmpBio,_tmpIsCreator,_tmpIsAdmin,_tmpCreatorType,_tmpCertificationStatus,_tmpCoinBalance,_tmpCurrentStreak,_tmpReadingTimeMinutes,_tmpBooksRead,_tmpWeeklyReadingMinutes,_tmpWeeklyBooksRead,_tmpLongestStreak,_tmpRank,_tmpCreatedAt,_tmpUpdatedAt);
          } else {
            _result = null;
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
  public Flow<UserEntity> getCurrentUser() {
    final String _sql = "SELECT * FROM users LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<UserEntity>() {
      @Override
      @Nullable
      public UserEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatarUrl");
          final int _cursorIndexOfBio = CursorUtil.getColumnIndexOrThrow(_cursor, "bio");
          final int _cursorIndexOfIsCreator = CursorUtil.getColumnIndexOrThrow(_cursor, "isCreator");
          final int _cursorIndexOfIsAdmin = CursorUtil.getColumnIndexOrThrow(_cursor, "isAdmin");
          final int _cursorIndexOfCreatorType = CursorUtil.getColumnIndexOrThrow(_cursor, "creatorType");
          final int _cursorIndexOfCertificationStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "certificationStatus");
          final int _cursorIndexOfCoinBalance = CursorUtil.getColumnIndexOrThrow(_cursor, "coinBalance");
          final int _cursorIndexOfCurrentStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStreak");
          final int _cursorIndexOfReadingTimeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "readingTimeMinutes");
          final int _cursorIndexOfBooksRead = CursorUtil.getColumnIndexOrThrow(_cursor, "booksRead");
          final int _cursorIndexOfWeeklyReadingMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "weeklyReadingMinutes");
          final int _cursorIndexOfWeeklyBooksRead = CursorUtil.getColumnIndexOrThrow(_cursor, "weeklyBooksRead");
          final int _cursorIndexOfLongestStreak = CursorUtil.getColumnIndexOrThrow(_cursor, "longestStreak");
          final int _cursorIndexOfRank = CursorUtil.getColumnIndexOrThrow(_cursor, "rank");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final UserEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpBio;
            if (_cursor.isNull(_cursorIndexOfBio)) {
              _tmpBio = null;
            } else {
              _tmpBio = _cursor.getString(_cursorIndexOfBio);
            }
            final boolean _tmpIsCreator;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCreator);
            _tmpIsCreator = _tmp != 0;
            final boolean _tmpIsAdmin;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAdmin);
            _tmpIsAdmin = _tmp_1 != 0;
            final String _tmpCreatorType;
            if (_cursor.isNull(_cursorIndexOfCreatorType)) {
              _tmpCreatorType = null;
            } else {
              _tmpCreatorType = _cursor.getString(_cursorIndexOfCreatorType);
            }
            final String _tmpCertificationStatus;
            if (_cursor.isNull(_cursorIndexOfCertificationStatus)) {
              _tmpCertificationStatus = null;
            } else {
              _tmpCertificationStatus = _cursor.getString(_cursorIndexOfCertificationStatus);
            }
            final int _tmpCoinBalance;
            _tmpCoinBalance = _cursor.getInt(_cursorIndexOfCoinBalance);
            final int _tmpCurrentStreak;
            _tmpCurrentStreak = _cursor.getInt(_cursorIndexOfCurrentStreak);
            final int _tmpReadingTimeMinutes;
            _tmpReadingTimeMinutes = _cursor.getInt(_cursorIndexOfReadingTimeMinutes);
            final int _tmpBooksRead;
            _tmpBooksRead = _cursor.getInt(_cursorIndexOfBooksRead);
            final int _tmpWeeklyReadingMinutes;
            _tmpWeeklyReadingMinutes = _cursor.getInt(_cursorIndexOfWeeklyReadingMinutes);
            final int _tmpWeeklyBooksRead;
            _tmpWeeklyBooksRead = _cursor.getInt(_cursorIndexOfWeeklyBooksRead);
            final int _tmpLongestStreak;
            _tmpLongestStreak = _cursor.getInt(_cursorIndexOfLongestStreak);
            final String _tmpRank;
            _tmpRank = _cursor.getString(_cursorIndexOfRank);
            final String _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new UserEntity(_tmpId,_tmpName,_tmpEmail,_tmpAvatarUrl,_tmpBio,_tmpIsCreator,_tmpIsAdmin,_tmpCreatorType,_tmpCertificationStatus,_tmpCoinBalance,_tmpCurrentStreak,_tmpReadingTimeMinutes,_tmpBooksRead,_tmpWeeklyReadingMinutes,_tmpWeeklyBooksRead,_tmpLongestStreak,_tmpRank,_tmpCreatedAt,_tmpUpdatedAt);
          } else {
            _result = null;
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
