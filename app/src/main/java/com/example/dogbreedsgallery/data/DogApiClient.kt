package com.example.dogbreedsgallery.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object DogApiClient {

    private const val BASE_URL = "https://api.thedogapi.com/v1/"
    private const val API_KEY = "live_BYlJdzZQZzrTGqauSJJ0SDOKjjBF8mwBlKXeHnGYClWd9wT1ENSdujX6weG9opyn"

    val service: DogApiService by lazy {
        val httpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()
                    .addHeader("x-api-key", API_KEY)
                    .build()

                chain.proceed(request)
            }
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DogApiService::class.java)
    }
}