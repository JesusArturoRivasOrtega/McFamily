package com.example.mcfamily.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.example.mcfamily.data.repository.*
import com.example.mcfamily.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    @Provides @Singleton fun provideStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds @Singleton abstract fun bindFamilyRepository(impl: FamilyRepositoryImpl): FamilyRepository
    @Binds @Singleton abstract fun bindWellnessRepository(impl: WellnessRepositoryImpl): WellnessRepository
    @Binds @Singleton abstract fun bindAgendaRepository(impl: AgendaRepositoryImpl): AgendaRepository
    @Binds @Singleton abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): MemoryRepository
    @Binds @Singleton abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository
    @Binds @Singleton abstract fun bindResourceRepository(impl: ResourceRepositoryImpl): ResourceRepository
    // ── NUEVO: binding necesario para los minijuegos ──
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
}
