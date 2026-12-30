package com.rezalaki.cleanmvi.data

import com.rezalaki.cleanmvi.data.model.book.BooksResponse
import com.rezalaki.cleanmvi.data.remote.ApiService
import kotlinx.coroutines.delay
import retrofit2.Response
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class FakeApiService(
    private val pageSizeDefault: Int = 10,
    private val delayMillis: Long = 100L,
    private val failOnPage: Int? = 3
) : ApiService {

    override suspend fun searchBooks(title: String): Response<BooksResponse> {
        TODO("Provide the return value")
    }

    override suspend fun searchBooksPagination(
        title: String,
        page: Int,
        size: Int
    ): BooksResponse {
        if (delayMillis > 0L)
            delay(delayMillis.milliseconds)

        if (failOnPage == page) {
            throw IOException("Simulated failure on page $page")
        }

        val startIndex = (page - 1) * size + 1
        val docs = (startIndex until startIndex + size).map { index ->
            BooksResponse.Doc(
                key = "KEY_$index",
                title = "sample title $index",
                coverI = index,
                authorKey = null,
                coverHeight = null,
                coverWidth = null,
                ebookAccess = null,
                editionCount = null,
                firstPublishYear = null,
                hasFulltext = null,
                ia = null,
                iaCollection = null,
                language = null,
                publicScanB = null,
                authorName = null,
            )
        }

        return BooksResponse(
            docs = docs,
            documentationUrl = null,
            numFound = null,
            offset = null,
            q = null,
            start = null,
            numFoundExact = null
        )
    }

}