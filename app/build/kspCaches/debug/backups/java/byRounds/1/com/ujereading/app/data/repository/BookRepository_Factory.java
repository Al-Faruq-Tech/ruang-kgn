package com.ujereading.app.data.repository;

import com.ujereading.app.data.local.BookDao;
import com.ujereading.app.data.local.ChapterDao;
import com.ujereading.app.data.network.ContentService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class BookRepository_Factory implements Factory<BookRepository> {
  private final Provider<BookDao> bookDaoProvider;

  private final Provider<ChapterDao> chapterDaoProvider;

  private final Provider<ContentService> contentServiceProvider;

  public BookRepository_Factory(Provider<BookDao> bookDaoProvider,
      Provider<ChapterDao> chapterDaoProvider, Provider<ContentService> contentServiceProvider) {
    this.bookDaoProvider = bookDaoProvider;
    this.chapterDaoProvider = chapterDaoProvider;
    this.contentServiceProvider = contentServiceProvider;
  }

  @Override
  public BookRepository get() {
    return newInstance(bookDaoProvider.get(), chapterDaoProvider.get(), contentServiceProvider.get());
  }

  public static BookRepository_Factory create(Provider<BookDao> bookDaoProvider,
      Provider<ChapterDao> chapterDaoProvider, Provider<ContentService> contentServiceProvider) {
    return new BookRepository_Factory(bookDaoProvider, chapterDaoProvider, contentServiceProvider);
  }

  public static BookRepository newInstance(BookDao bookDao, ChapterDao chapterDao,
      ContentService contentService) {
    return new BookRepository(bookDao, chapterDao, contentService);
  }
}
