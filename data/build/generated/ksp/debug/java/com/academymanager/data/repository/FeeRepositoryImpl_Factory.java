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
public final class FeeRepositoryImpl_Factory implements Factory<FeeRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  public FeeRepositoryImpl_Factory(Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
  }

  @Override
  public FeeRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get());
  }

  public static FeeRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    return new FeeRepositoryImpl_Factory(firebaseDataSourceProvider);
  }

  public static FeeRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource) {
    return new FeeRepositoryImpl(firebaseDataSource);
  }
}
