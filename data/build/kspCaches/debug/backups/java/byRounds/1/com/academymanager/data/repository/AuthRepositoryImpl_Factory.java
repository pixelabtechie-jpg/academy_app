package com.academymanager.data.repository;

import com.academymanager.data.remote.FirebaseDataSource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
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
public final class AuthRepositoryImpl_Factory implements Factory<AuthRepositoryImpl> {
  private final Provider<FirebaseDataSource> firebaseDataSourceProvider;

  private final Provider<FirebaseAuth> authProvider;

  private final Provider<FirebaseFirestore> firestoreProvider;

  public AuthRepositoryImpl_Factory(Provider<FirebaseDataSource> firebaseDataSourceProvider,
      Provider<FirebaseAuth> authProvider, Provider<FirebaseFirestore> firestoreProvider) {
    this.firebaseDataSourceProvider = firebaseDataSourceProvider;
    this.authProvider = authProvider;
    this.firestoreProvider = firestoreProvider;
  }

  @Override
  public AuthRepositoryImpl get() {
    return newInstance(firebaseDataSourceProvider.get(), authProvider.get(), firestoreProvider.get());
  }

  public static AuthRepositoryImpl_Factory create(
      Provider<FirebaseDataSource> firebaseDataSourceProvider, Provider<FirebaseAuth> authProvider,
      Provider<FirebaseFirestore> firestoreProvider) {
    return new AuthRepositoryImpl_Factory(firebaseDataSourceProvider, authProvider, firestoreProvider);
  }

  public static AuthRepositoryImpl newInstance(FirebaseDataSource firebaseDataSource,
      FirebaseAuth auth, FirebaseFirestore firestore) {
    return new AuthRepositoryImpl(firebaseDataSource, auth, firestore);
  }
}
