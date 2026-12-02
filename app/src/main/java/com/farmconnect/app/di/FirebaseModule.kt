package com.farmconnect.app.di

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseApp(@ApplicationContext context: Context): FirebaseApp? {
        return try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            } else {
                FirebaseApp.getInstance()
            }
        } catch (e: Exception) {
            null
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(app: FirebaseApp?): FirebaseAuth? {
        return try {
            if (app != null) FirebaseAuth.getInstance(app) else FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(app: FirebaseApp?): FirebaseFirestore? {
        return try {
            if (app != null) FirebaseFirestore.getInstance(app) else FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseStorage(app: FirebaseApp?): FirebaseStorage? {
        return try {
            if (app != null) FirebaseStorage.getInstance(app) else FirebaseStorage.getInstance()
        } catch (e: Exception) {
            null
        }
    }
}
