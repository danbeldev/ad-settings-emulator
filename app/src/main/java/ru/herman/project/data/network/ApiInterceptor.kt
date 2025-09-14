package ru.herman.project.data.network

import okhttp3.Interceptor
import okhttp3.Response
import ru.herman.project.BuildConfig
import java.io.IOException

class ApiInterceptor() : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val modifiedRequest = originalRequest.newBuilder().apply {
            addHeader("X-BASE-API-KEY", BuildConfig.BASE_API_KEY)
            if (!BuildConfig.ADMIN_API_KEY.isEmpty())
                addHeader("X-ADMIN-API-KEY", BuildConfig.ADMIN_API_KEY)
        }.build()

        return chain.proceed(modifiedRequest)
    }
}

class AuthInterceptor(
    private val onUnauthorized: () -> Unit
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code == 401) {
            onUnauthorized()
        }

        return response
    }
}