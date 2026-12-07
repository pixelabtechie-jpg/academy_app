package com.academymanager.data.repository;

import com.academymanager.data.remote.FirebaseDataSource;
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
public final class NotificationRepositoryImpl_Factory implements Factory<NotificationRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  public NotificationRepositoryImpl_Factory(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
  }

  @Override
  public NotificationRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get());
  }

  public static NotificationRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    return new NotificationRepositoryImpl_Factory(firebaseDataSourceProvider);
  }

  public static NotificationRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource) {
    return new NotificationRepositoryImpl(firebaseDataSource);
  }
}
