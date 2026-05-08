package com.jeff.eduguide.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jeff.eduguide.BuildConfig
import com.jeff.eduguide.ai.*
import com.jeff.eduguide.auth.*
import com.jeff.eduguide.data.UniGuideDatabase
import com.jeff.eduguide.data.programme.*
import com.jeff.eduguide.data.user.*
import com.jeff.eduguide.payment.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = Firebase.firestore

    @Provides @Singleton
    fun provideFirebaseFunctions(): FirebaseFunctions = Firebase.functions

    @Provides @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = Firebase.storage

    @Provides @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Provides @Singleton
    fun provideProgrammeRepository(impl: ProgrammeRepositoryImpl): ProgrammeRepository = impl

    @Provides @Singleton
    fun provideUserRepository(impl: UserRepositoryImpl): UserRepository = impl

    @Provides @Singleton
    fun provideChatRepository(): ChatRepository = ChatRepository()

    @Provides @Singleton
    fun provideMpesaRepository(impl: MpesaRepositoryImpl): MpesaRepository = impl



    @Provides @Singleton
    fun provideUniGuideDatabase(@ApplicationContext context: Context): UniGuideDatabase =
        Room.databaseBuilder(context, UniGuideDatabase::class.java, UniGuideDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideProgrammeDao(db: UniGuideDatabase): ProgrammeDao = db.programmeDao()

    @Provides @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("uniguide_prefs") }
        )

    @Provides @Singleton
    fun provideGson(): Gson = GsonBuilder().create()
}
