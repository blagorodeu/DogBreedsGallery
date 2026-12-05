package com.example.dogbreedsgallery

import android.content.Context
import androidx.room.Room
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AppDependencies {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // Room
    val database: BreedRoomDatabase by lazy {
        Room.databaseBuilder(appContext, BreedRoomDatabase::class.java, "dog_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val breedDao: BreedDao by lazy { database.breedDao() }

    // Retrofit
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val authenticatedRequest = originalRequest.newBuilder()
            .header("x-api-key", "live_D0awCh8kzmZhyyGwTWw6UM4pgpfzd5JVrWxEYGCjycTMoT0R5W3xzHy8Qg1WEs1e")
            .build()
        chain.proceed(authenticatedRequest)
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    val dogApi: DogApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.thedogapi.com/v1/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DogApi::class.java)
    }

    // Репозиторий
    val breedRepository: BreedRepository by lazy {
        BreedRepository(
            remote = RemoteDataSource(dogApi),
            local = LocalDataSource(breedDao)
        )
    }
}