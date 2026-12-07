package com.academymanager.data.di;

import android.content.Context;
import com.academymanager.data.local.AcademyDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class DatabaseModule_ProvideAcademyDatabaseFactory implements Factory<AcademyDatabase> {
  private final Provider<Context> contextProvider;

  public DatabaseModule_ProvideAcademyDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AcademyDatabase get() {
    return provideAcademyDatabase(contextProvider.get());
  }

  public static DatabaseModule_ProvideAcademyDatabaseFactory create(
      Provider<Context> contextProvider) {
    return new DatabaseModule_ProvideAcademyDatabaseFactory(contextProvider);
  }

  public static AcademyDatabase provideAcademyDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideAcademyDatabase(context));
  }
}
