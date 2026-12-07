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
public final class CoachRepositoryImpl_Factory implements Factory<CoachRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  public CoachRepositoryImpl_Factory(Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
  }

  @Override
  public CoachRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get());
  }

  public static CoachRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider) {
    return new CoachRepositoryImpl_Factory(firebaseDataSourceProvider);
  }

  public static CoachRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource) {
    return new CoachRepositoryImpl(firebaseDataSource);
  }
}
