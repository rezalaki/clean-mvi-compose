package com.rezalaki.cleanmvi.data.remote

import okhttp3.Interceptor
import okhttp3.Response


class ApiResultLimitInterceptor: Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        try {
            val request = chain.request()
            val httpUrl = request.url.newBuilder()
//            .addQueryParameter("limit", "10)
                .build()
            val newRequest = request.newBuilder()
                .addHeader("Content-Type", "application/json")
                .url(httpUrl)
                .build()
            return chain.proceed(newRequest)
        }catch (ex: Exception) {
            throw IllegalArgumentException(ex)
        }
    }
}