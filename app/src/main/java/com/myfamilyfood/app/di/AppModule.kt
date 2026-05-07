package com.myfamilyfood.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.myfamilyfood.app.data.repository.AuthRepositoryImpl
import com.myfamilyfood.app.data.repository.InvitationRepositoryImpl
import com.myfamilyfood.app.data.repository.ShoppingListRepositoryImpl
import com.myfamilyfood.app.data.repository.UserRepositoryImpl
import com.myfamilyfood.app.domain.repository.AuthRepository
import com.myfamilyfood.app.domain.repository.InvitationRepository
import com.myfamilyfood.app.domain.repository.ShoppingListRepository
import com.myfamilyfood.app.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideAuthRepository(
        firebaseAuth: FirebaseAuth
    ): AuthRepository = AuthRepositoryImpl(firebaseAuth)

    @Provides
    @Singleton
    fun provideUserRepository(
        firestore: FirebaseFirestore
    ): UserRepository = UserRepositoryImpl(firestore)

    @Provides
    @Singleton
    fun provideShoppingListRepository(
        firestore: FirebaseFirestore
    ): ShoppingListRepository = ShoppingListRepositoryImpl(firestore)

    @Provides
    @Singleton
    fun provideInvitationRepository(
        firestore: FirebaseFirestore
    ): InvitationRepository = InvitationRepositoryImpl(firestore)
}
