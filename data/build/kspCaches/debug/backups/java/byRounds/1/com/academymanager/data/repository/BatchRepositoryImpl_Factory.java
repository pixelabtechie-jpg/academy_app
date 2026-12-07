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
public final class BatchRepositoryImpl_Factory implements Factory<BatchRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  public BatchRepositoryImpl_Factory(Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
  }

  @Override
  public BatchRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get());
  }

  public static BatchRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    return new BatchRepositoryImpl_Factory(firebaseDataSourceProvider);
  }

  public static BatchRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource) {
    return new BatchRepositoryImpl(firebaseDataSource);
  }
}
