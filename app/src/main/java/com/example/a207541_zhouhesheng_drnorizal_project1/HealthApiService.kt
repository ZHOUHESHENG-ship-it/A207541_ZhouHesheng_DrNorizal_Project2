package com.example.a207541_zhouhesheng_drnorizal_project1

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class AdviceResponse(val slip: Slip)
data class Slip(val id: Int, val advice: String)

interface HealthApiService {
    @GET("advice")
    suspend fun getDailyAdvice(): AdviceResponse
}

object RetrofitInstance {
    val api: HealthApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.adviceslip.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HealthApiService::class.java)
    }
}