package com.jurado.shopapp.di

import com.jurado.shopapp.data.repository.AuthRepositoryImpl
import com.jurado.shopapp.data.repository.CategoryRepositoryImpl
import com.jurado.shopapp.data.repository.OrderRepositoryImpl
import com.jurado.shopapp.data.repository.ProductRepositoryImpl
import com.jurado.shopapp.data.repository.UserRepositoryImpl
import com.jurado.shopapp.domain.repository.AuthRepository
import com.jurado.shopapp.domain.repository.CategoryRepository
import com.jurado.shopapp.domain.repository.OrderRepository
import com.jurado.shopapp.domain.repository.ProductRepository
import com.jurado.shopapp.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    // di/RepositoryModule.kt — agregar binding
    @Binds @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    @Binds @Singleton abstract fun bindUserRepository    (impl: UserRepositoryImpl): UserRepository

}
