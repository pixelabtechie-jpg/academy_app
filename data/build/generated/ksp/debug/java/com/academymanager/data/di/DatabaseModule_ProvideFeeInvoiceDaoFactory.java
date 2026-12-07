package com.academymanager.data.di;

import com.academymanager.data.local.AcademyDatabase;
import com.academymanager.data.local.dao.FeeInvoiceDao;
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
public final class DatabaseModule_ProvideFeeInvoiceDaoFactory implements Factory<FeeInvoiceDao> {
  private final Provider<AcademyDatabase> databaseProvider;

  public DatabaseModule_ProvideFeeInvoiceDaoFactory(Provider<AcademyDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public FeeInvoiceDao get() {
    return provideFeeInvoiceDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideFeeInvoiceDaoFactory create(
      Provider<AcademyDatabase> databaseProvider) {
    return new DatabaseModule_ProvideFeeInvoiceDaoFactory(databaseProvider);
  }

  public static FeeInvoiceDao provideFeeInvoiceDao(AcademyDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideFeeInvoiceDao(database));
  }
}
