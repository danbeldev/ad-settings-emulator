package ru.herman.project.data.network

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Query

interface IpNetworkApi {

    @GET(".")
    suspend fun getIp(
        @Query("format") format: String = "json"
    ): Response<Ip>
}

data class Ip(
    val ip: String
)

val ipNetworkApi by lazy {
    Retrofit.Builder()
        .baseUrl("https://api.ipify.org")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create<IpNetworkApi>()
}