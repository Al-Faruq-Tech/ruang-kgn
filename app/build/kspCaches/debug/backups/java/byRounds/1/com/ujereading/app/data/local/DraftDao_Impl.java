package com.ujereading.app.data.local;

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
public final class DraftDao_Impl implements DraftDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DraftEntity> __insertionAdapterOfDraftEntity;

  private final EntityInsertionAdapter<DraftChapterEntity> __insertionAdapterOfDraftChapterEntity;

  private final EntityDeletionOrUpdateAdapter<DraftEntity> __updateAdapterOfDraftEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearUserDrafts;

  private final SharedSQLiteStatement __preparedStmtOfUpdateDraft;

  private final SharedSQLiteStatement __preparedStmtOfMarkPublished;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDraft;

  private final SharedSQLiteStatement __preparedStmtOfClearPublished;

  private final SharedSQLiteStatement __preparedStmtOfDeleteChapter;

  private final SharedSQLiteStatement __preparedStmtOfDeleteChapters;

  public DraftDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDraftEntity = new EntityInsertionAdapter<DraftEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `drafts` (`id`,`userId`,`title`,`content`,`contentType`,`genre`,`coverUrl`,`pricingType`,`isPublished`,`publishedId`,`createdAt`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DraftEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUserId());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getContent());
        statement.bindString(5, entity.getContentType());
        if (entity.getGenre() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getGenre());
        }
        if (entity.getCoverUrl() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getCoverUrl());
        }
        statement.bindString(8, entity.getPricingType());
        final int _tmp = entity.isPublished() ? 1 : 0;
        statement.bindLong(9, _tmp);
        if (entity.getPublishedId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getPublishedId());
        }
        statement.bindLong(11, entity.getCreatedAt());
        statement.bindLong(12, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfDraftChapterEntity = new EntityInsertionAdapter<DraftChapterEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `draft_chapters` (`id`,`draftId`,`title`,`content`,`chapterNumber`,`updatedAt`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DraftChapterEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getDraftId());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getContent());
        statement.bindLong(5, entity.getChapterNumber());
        statement.bindLong(6, entity.getUpdatedAt());
      }
    };
    this.__updateAdapterOfDraftEntity = new EntityDeletionOrUpdateAdapter<DraftEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `drafts` SET `id` = ?,`userId` = ?,`title` = ?,`content` = ?,`contentType` = ?,`genre` = ?,`coverUrl` = ?,`pricingType` = ?,`isPublished` = ?,`publishedId` = ?,`createdAt` = ?,`updatedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DraftEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getUserId());
        statement.bindString(3, entity.getTitle());
        statement.bindString(4, entity.getContent());
        statement.bindString(5, entity.getContentType());
        if (entity.getGenre() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getGenre());
        }
        if (entity.getCoverUrl() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getCoverUrl());
        }
        statement.bindString(8, entity.getPricingType());
        final int _tmp = entity.isPublished() ? 1 : 0;
        statement.bindLong(9, _tmp);
        if (entity.getPublishedId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getPublishedId());
        }
        statement.bindLong(11, entity.getCreatedAt());
        statement.bindLong(12, entity.getUpdatedAt());
        statement.bindString(13, entity.getId());
      }
    };
    this.__preparedStmtOfClearUserDrafts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM drafts WHERE userId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateDraft = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE drafts SET title = ?, content = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkPublished = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE drafts SET isPublished = 1, publishedId = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDraft = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM drafts WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearPublished = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM drafts WHERE isPublished = 1";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteChapter = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM draft_chapters WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteChapters = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM draft_chapters WHERE draftId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertDraft(final DraftEntity draft, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDraftEntity.insert(draft);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertChapter(final DraftChapterEntity chapter,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDraftChapterEntity.insert(chapter);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final DraftEntity draft, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDraftEntity.handle(draft);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearUserDrafts(final String userId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearUserDrafts.acquire();
        int _argIndex = 1;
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
          __preparedStmtOfClearUserDrafts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateDraft(final String draftId, final String title, final String content,
      final long updatedAt, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateDraft.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, title);
        _argIndex = 2;
        _stmt.bindString(_argIndex, content);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 4;
        _stmt.bindString(_argIndex, draftId);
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
          __preparedStmtOfUpdateDraft.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markPublished(final String draftId, final String publishedId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkPublished.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, publishedId);
        _argIndex = 2;
        _stmt.bindString(_argIndex, draftId);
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
          __preparedStmtOfMarkPublished.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteDraft(final String draftId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDraft.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, draftId);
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
          __preparedStmtOfDeleteDraft.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearPublished(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearPublished.acquire();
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
          __preparedStmtOfClearPublished.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteChapter(final String chapterId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteChapter.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, chapterId);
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
          __preparedStmtOfDeleteChapter.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteChapters(final String draftId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteChapters.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, draftId);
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
          __preparedStmtOfDeleteChapters.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DraftEntity>> getDrafts(final String userId) {
    final String _sql = "SELECT * FROM drafts WHERE userId = ? AND isPublished = 0 ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"drafts"}, new Callable<List<DraftEntity>>() {
      @Override
      @NonNull
      public List<DraftEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfContentType = CursorUtil.getColumnIndexOrThrow(_cursor, "contentType");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final int _cursorIndexOfCoverUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "coverUrl");
          final int _cursorIndexOfPricingType = CursorUtil.getColumnIndexOrThrow(_cursor, "pricingType");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfPublishedId = CursorUtil.getColumnIndexOrThrow(_cursor, "publishedId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<DraftEntity> _result = new ArrayList<DraftEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DraftEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final String _tmpContentType;
            _tmpContentType = _cursor.getString(_cursorIndexOfContentType);
            final String _tmpGenre;
            if (_cursor.isNull(_cursorIndexOfGenre)) {
              _tmpGenre = null;
            } else {
              _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            }
            final String _tmpCoverUrl;
            if (_cursor.isNull(_cursorIndexOfCoverUrl)) {
              _tmpCoverUrl = null;
            } else {
              _tmpCoverUrl = _cursor.getString(_cursorIndexOfCoverUrl);
            }
            final String _tmpPricingType;
            _tmpPricingType = _cursor.getString(_cursorIndexOfPricingType);
            final boolean _tmpIsPublished;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPublished);
            _tmpIsPublished = _tmp != 0;
            final String _tmpPublishedId;
            if (_cursor.isNull(_cursorIndexOfPublishedId)) {
              _tmpPublishedId = null;
            } else {
              _tmpPublishedId = _cursor.getString(_cursorIndexOfPublishedId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new DraftEntity(_tmpId,_tmpUserId,_tmpTitle,_tmpContent,_tmpContentType,_tmpGenre,_tmpCoverUrl,_tmpPricingType,_tmpIsPublished,_tmpPublishedId,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Object getDraft(final String draftId,
      final Continuation<? super DraftEntity> $completion) {
    final String _sql = "SELECT * FROM drafts WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, draftId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DraftEntity>() {
      @Override
      @Nullable
      public DraftEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfContentType = CursorUtil.getColumnIndexOrThrow(_cursor, "contentType");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final int _cursorIndexOfCoverUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "coverUrl");
          final int _cursorIndexOfPricingType = CursorUtil.getColumnIndexOrThrow(_cursor, "pricingType");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfPublishedId = CursorUtil.getColumnIndexOrThrow(_cursor, "publishedId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final DraftEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final String _tmpContentType;
            _tmpContentType = _cursor.getString(_cursorIndexOfContentType);
            final String _tmpGenre;
            if (_cursor.isNull(_cursorIndexOfGenre)) {
              _tmpGenre = null;
            } else {
              _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            }
            final String _tmpCoverUrl;
            if (_cursor.isNull(_cursorIndexOfCoverUrl)) {
              _tmpCoverUrl = null;
            } else {
              _tmpCoverUrl = _cursor.getString(_cursorIndexOfCoverUrl);
            }
            final String _tmpPricingType;
            _tmpPricingType = _cursor.getString(_cursorIndexOfPricingType);
            final boolean _tmpIsPublished;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPublished);
            _tmpIsPublished = _tmp != 0;
            final String _tmpPublishedId;
            if (_cursor.isNull(_cursorIndexOfPublishedId)) {
              _tmpPublishedId = null;
            } else {
              _tmpPublishedId = _cursor.getString(_cursorIndexOfPublishedId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new DraftEntity(_tmpId,_tmpUserId,_tmpTitle,_tmpContent,_tmpContentType,_tmpGenre,_tmpCoverUrl,_tmpPricingType,_tmpIsPublished,_tmpPublishedId,_tmpCreatedAt,_tmpUpdatedAt);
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

  @Override
  public Object getDraftByPublishedId(final String publishedId,
      final Continuation<? super DraftEntity> $completion) {
    final String _sql = "SELECT * FROM drafts WHERE publishedId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, publishedId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DraftEntity>() {
      @Override
      @Nullable
      public DraftEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfContentType = CursorUtil.getColumnIndexOrThrow(_cursor, "contentType");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final int _cursorIndexOfCoverUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "coverUrl");
          final int _cursorIndexOfPricingType = CursorUtil.getColumnIndexOrThrow(_cursor, "pricingType");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfPublishedId = CursorUtil.getColumnIndexOrThrow(_cursor, "publishedId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final DraftEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final String _tmpContentType;
            _tmpContentType = _cursor.getString(_cursorIndexOfContentType);
            final String _tmpGenre;
            if (_cursor.isNull(_cursorIndexOfGenre)) {
              _tmpGenre = null;
            } else {
              _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            }
            final String _tmpCoverUrl;
            if (_cursor.isNull(_cursorIndexOfCoverUrl)) {
              _tmpCoverUrl = null;
            } else {
              _tmpCoverUrl = _cursor.getString(_cursorIndexOfCoverUrl);
            }
            final String _tmpPricingType;
            _tmpPricingType = _cursor.getString(_cursorIndexOfPricingType);
            final boolean _tmpIsPublished;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPublished);
            _tmpIsPublished = _tmp != 0;
            final String _tmpPublishedId;
            if (_cursor.isNull(_cursorIndexOfPublishedId)) {
              _tmpPublishedId = null;
            } else {
              _tmpPublishedId = _cursor.getString(_cursorIndexOfPublishedId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new DraftEntity(_tmpId,_tmpUserId,_tmpTitle,_tmpContent,_tmpContentType,_tmpGenre,_tmpCoverUrl,_tmpPricingType,_tmpIsPublished,_tmpPublishedId,_tmpCreatedAt,_tmpUpdatedAt);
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

  @Override
  public Object getMostRecentDraft(final String userId,
      final Continuation<? super DraftEntity> $completion) {
    final String _sql = "SELECT * FROM drafts WHERE userId = ? ORDER BY updatedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DraftEntity>() {
      @Override
      @Nullable
      public DraftEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfContentType = CursorUtil.getColumnIndexOrThrow(_cursor, "contentType");
          final int _cursorIndexOfGenre = CursorUtil.getColumnIndexOrThrow(_cursor, "genre");
          final int _cursorIndexOfCoverUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "coverUrl");
          final int _cursorIndexOfPricingType = CursorUtil.getColumnIndexOrThrow(_cursor, "pricingType");
          final int _cursorIndexOfIsPublished = CursorUtil.getColumnIndexOrThrow(_cursor, "isPublished");
          final int _cursorIndexOfPublishedId = CursorUtil.getColumnIndexOrThrow(_cursor, "publishedId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final DraftEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final String _tmpContentType;
            _tmpContentType = _cursor.getString(_cursorIndexOfContentType);
            final String _tmpGenre;
            if (_cursor.isNull(_cursorIndexOfGenre)) {
              _tmpGenre = null;
            } else {
              _tmpGenre = _cursor.getString(_cursorIndexOfGenre);
            }
            final String _tmpCoverUrl;
            if (_cursor.isNull(_cursorIndexOfCoverUrl)) {
              _tmpCoverUrl = null;
            } else {
              _tmpCoverUrl = _cursor.getString(_cursorIndexOfCoverUrl);
            }
            final String _tmpPricingType;
            _tmpPricingType = _cursor.getString(_cursorIndexOfPricingType);
            final boolean _tmpIsPublished;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsPublished);
            _tmpIsPublished = _tmp != 0;
            final String _tmpPublishedId;
            if (_cursor.isNull(_cursorIndexOfPublishedId)) {
              _tmpPublishedId = null;
            } else {
              _tmpPublishedId = _cursor.getString(_cursorIndexOfPublishedId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new DraftEntity(_tmpId,_tmpUserId,_tmpTitle,_tmpContent,_tmpContentType,_tmpGenre,_tmpCoverUrl,_tmpPricingType,_tmpIsPublished,_tmpPublishedId,_tmpCreatedAt,_tmpUpdatedAt);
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

  @Override
  public Flow<List<DraftChapterEntity>> getChaptersFlow(final String draftId) {
    final String _sql = "SELECT * FROM draft_chapters WHERE draftId = ? ORDER BY chapterNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, draftId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"draft_chapters"}, new Callable<List<DraftChapterEntity>>() {
      @Override
      @NonNull
      public List<DraftChapterEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDraftId = CursorUtil.getColumnIndexOrThrow(_cursor, "draftId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfChapterNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterNumber");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<DraftChapterEntity> _result = new ArrayList<DraftChapterEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DraftChapterEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDraftId;
            _tmpDraftId = _cursor.getString(_cursorIndexOfDraftId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final int _tmpChapterNumber;
            _tmpChapterNumber = _cursor.getInt(_cursorIndexOfChapterNumber);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new DraftChapterEntity(_tmpId,_tmpDraftId,_tmpTitle,_tmpContent,_tmpChapterNumber,_tmpUpdatedAt);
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
  public Object getChapters(final String draftId,
      final Continuation<? super List<DraftChapterEntity>> $completion) {
    final String _sql = "SELECT * FROM draft_chapters WHERE draftId = ? ORDER BY chapterNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, draftId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DraftChapterEntity>>() {
      @Override
      @NonNull
      public List<DraftChapterEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDraftId = CursorUtil.getColumnIndexOrThrow(_cursor, "draftId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfChapterNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterNumber");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<DraftChapterEntity> _result = new ArrayList<DraftChapterEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DraftChapterEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDraftId;
            _tmpDraftId = _cursor.getString(_cursorIndexOfDraftId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final int _tmpChapterNumber;
            _tmpChapterNumber = _cursor.getInt(_cursorIndexOfChapterNumber);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new DraftChapterEntity(_tmpId,_tmpDraftId,_tmpTitle,_tmpContent,_tmpChapterNumber,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getChapter(final String chapterId,
      final Continuation<? super DraftChapterEntity> $completion) {
    final String _sql = "SELECT * FROM draft_chapters WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, chapterId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DraftChapterEntity>() {
      @Override
      @Nullable
      public DraftChapterEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDraftId = CursorUtil.getColumnIndexOrThrow(_cursor, "draftId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
          final int _cursorIndexOfChapterNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "chapterNumber");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final DraftChapterEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpDraftId;
            _tmpDraftId = _cursor.getString(_cursorIndexOfDraftId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpContent;
            _tmpContent = _cursor.getString(_cursorIndexOfContent);
            final int _tmpChapterNumber;
            _tmpChapterNumber = _cursor.getInt(_cursorIndexOfChapterNumber);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new DraftChapterEntity(_tmpId,_tmpDraftId,_tmpTitle,_tmpContent,_tmpChapterNumber,_tmpUpdatedAt);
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
