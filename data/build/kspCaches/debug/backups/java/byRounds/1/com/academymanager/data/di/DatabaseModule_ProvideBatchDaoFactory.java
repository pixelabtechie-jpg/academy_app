package com.academymanager.data.di;

import com.academymanager.data.local.AcademyDatabase;
import com.academymanager.data.local.dao.BatchDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideBatchDaoFactory implements Factory<BatchDao> {
  private final Provider<AcademyDatabase> databaseProvider;

  public DatabaseModule_ProvideBatchDaoFactory(Provider<AcademyDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public BatchDao get() {
    return provideBatchDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideBatchDaoFactory create(
      Provider<AcademyDatabase> databaseProvider) {
    return new DatabaseModule_ProvideBatchDaoFactory(databaseProvider);
  }

  public static BatchDao provideBatchDao(AcademyDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideBatchDao(database));
  }
}
