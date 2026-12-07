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
public final class AttendanceRepositoryImpl_Factory implements Factory<AttendanceRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  public AttendanceRepositoryImpl_Factory(Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
  }

  @Override
  public AttendanceRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get());
  }

  public static AttendanceRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    return new AttendanceRepositoryImpl_Factory(firebaseDataSourceProvider);
  }

  public static AttendanceRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource) {
    return new AttendanceRepositoryImpl(firebaseDataSource);
  }
}
