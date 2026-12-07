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
public final class StudentRepositoryImpl_Factory implements Factory<StudentRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  public StudentRepositoryImpl_Factory(Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
  }

  @Override
  public StudentRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get());
  }

  public static StudentRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    return new StudentRepositoryImpl_Factory(firebaseDataSourceProvider);
  }

  public static StudentRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource) {
    return new StudentRepositoryImpl(firebaseDataSource);
  }
}
