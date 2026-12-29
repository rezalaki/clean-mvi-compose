package com.rezalaki.cleanmvi.data.remote

import com.rezalaki.cleanmvi.data.model.book.BooksResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query


interface ApiService {

    @GET("search.json")
    suspend fun searchBooks(@Query("title") title: String): Response<BooksResponse>


    @GET("search.json")
    suspend fun searchBooksPagination(
        @Query("title") title: String,
        @Query("page") page: Int,
        @Query("limit") size: Int
    ): BooksResponse

}