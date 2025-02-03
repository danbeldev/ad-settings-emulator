package ru.herman.project.data.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import ru.herman.project.BuildConfig

interface PayeerNetworkApi {

    @POST("/matstart/payeer/v1.0/transfer")
    suspend fun transfer(
        @Query("sum") sum: Double,
        @Query("to") to: String,
        @Header("X-API-KEY") apiKey: String = BuildConfig.API_KEY
    ): Response<Unit?>
}

val retrofit = Retrofit.Builder()
    .baseUrl("https://matstart.ru:30/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val payeerApi = retrofit.create(PayeerNetworkApi::class.java)
