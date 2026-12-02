package com.farmconnect.app.di

import android.content.Context
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.BrokerRepository
import com.farmconnect.app.data.repository.ChatRepository
import com.farmconnect.app.data.repository.NotificationRepository
import com.farmconnect.app.data.repository.OfferRepository
import com.farmconnect.app.data.repository.OrderRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.data.repository.QuestionRepository
import com.farmconnect.app.data.repository.ReviewRepository
import com.farmconnect.app.data.repository.impl.AuthRepositoryImpl
import com.farmconnect.app.data.repository.impl.BrokerRepositoryImpl
import com.farmconnect.app.data.repository.impl.ChatRepositoryImpl
import com.farmconnect.app.data.repository.impl.NotificationRepositoryImpl
import com.farmconnect.app.data.repository.impl.OfferRepositoryImpl
import com.farmconnect.app.data.repository.impl.OrderRepositoryImpl
import com.farmconnect.app.data.repository.impl.ProductRepositoryImpl
import com.farmconnect.app.data.repository.impl.QuestionRepositoryImpl
import com.farmconnect.app.data.repository.impl.ReviewRepositoryImpl
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

object AppContainer {

    private var _appContext: Context? = null
    val appContext: Context?
        get() = _appContext

    private var firebaseApp: FirebaseApp? = null
    private var firebaseAuth: FirebaseAuth? = null
    private var firebaseFirestore: FirebaseFirestore? = null
    private var firebaseStorage: FirebaseStorage? = null

    fun initialize(context: Context) {
        _appContext = context.applicationContext
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                firebaseApp = FirebaseApp.initializeApp(context)
            } else {
                firebaseApp = FirebaseApp.getInstance()
            }
            firebaseAuth = FirebaseAuth.getInstance()
            firebaseFirestore = FirebaseFirestore.getInstance()
            firebaseStorage = FirebaseStorage.getInstance()
        } catch (e: Exception) {
            // Safe fallback if Firebase config is uninitialized
        }
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(firebaseAuth, firebaseFirestore, appContext)
    }

    val productRepository: ProductRepository by lazy {
        ProductRepositoryImpl(firebaseFirestore, firebaseStorage, appContext)
    }

    val offerRepository: OfferRepository by lazy {
        OfferRepositoryImpl(firebaseFirestore)
    }

    val questionRepository: QuestionRepository by lazy {
        QuestionRepositoryImpl(firebaseFirestore)
    }

    val chatRepository: ChatRepository by lazy {
        ChatRepositoryImpl(firebaseFirestore, firebaseAuth)
    }

    val orderRepository: OrderRepository by lazy {
        OrderRepositoryImpl(firebaseFirestore)
    }

    val reviewRepository: ReviewRepository by lazy {
        ReviewRepositoryImpl(firebaseFirestore)
    }

    val brokerRepository: BrokerRepository by lazy {
        BrokerRepositoryImpl(firebaseFirestore, productRepository)
    }

    val notificationRepository: NotificationRepository by lazy {
        NotificationRepositoryImpl(firebaseFirestore)
    }
}
