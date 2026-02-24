package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.network.ContentService;
import com.ujereading.app.data.network.QueueService;
import com.ujereading.app.data.network.ReportService;
import com.ujereading.app.data.repository.BookRepository;
import com.ujereading.app.data.repository.SocialRepository;
import com.ujereading.app.data.repository.UserRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class BookDetailViewModel_Factory implements Factory<BookDetailViewModel> {
  private final Provider<ContentService> contentServiceProvider;

  private final Provider<QueueService> queueServiceProvider;

  private final Provider<SocialRepository> socialRepositoryProvider;

  private final Provider<UserRepository> userRepositoryProvider;

  private final Provider<BookRepository> bookRepositoryProvider;

  private final Provider<ReportService> reportServiceProvider;

  public BookDetailViewModel_Factory(Provider<ContentService> contentServiceProvider,
      Provider<QueueService> queueServiceProvider,
      Provider<SocialRepository> socialRepositoryProvider,
      Provider<UserRepository> userRepositoryProvider,
      Provider<BookRepository> bookRepositoryProvider,
      Provider<ReportService> reportServiceProvider) {
    this.contentServiceProvider = contentServiceProvider;
    this.queueServiceProvider = queueServiceProvider;
    this.socialRepositoryProvider = socialRepositoryProvider;
    this.userRepositoryProvider = userRepositoryProvider;
    this.bookRepositoryProvider = bookRepositoryProvider;
    this.reportServiceProvider = reportServiceProvider;
  }

  @Override
  public BookDetailViewModel get() {
    return newInstance(contentServiceProvider.get(), queueServiceProvider.get(), socialRepositoryProvider.get(), userRepositoryProvider.get(), bookRepositoryProvider.get(), reportServiceProvider.get());
  }

  public static BookDetailViewModel_Factory create(Provider<ContentService> contentServiceProvider,
      Provider<QueueService> queueServiceProvider,
      Provider<SocialRepository> socialRepositoryProvider,
      Provider<UserRepository> userRepositoryProvider,
      Provider<BookRepository> bookRepositoryProvider,
      Provider<ReportService> reportServiceProvider) {
    return new BookDetailViewModel_Factory(contentServiceProvider, queueServiceProvider, socialRepositoryProvider, userRepositoryProvider, bookRepositoryProvider, reportServiceProvider);
  }

  public static BookDetailViewModel newInstance(ContentService contentService,
      QueueService queueService, SocialRepository socialRepository, UserRepository userRepository,
      BookRepository bookRepository, ReportService reportService) {
    return new BookDetailViewModel(contentService, queueService, socialRepository, userRepository, bookRepository, reportService);
  }
}
