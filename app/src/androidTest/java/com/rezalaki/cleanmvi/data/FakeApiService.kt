package com.rezalaki.cleanmvi.data

import com.rezalaki.cleanmvi.data.model.book.BooksResponse
import com.rezalaki.cleanmvi.data.remote.ApiService
import kotlinx.coroutines.delay
import retrofit2.Response
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class FakeApiService(
    private val delayMillis: Long = 100L,
    private val failOnPage: Int = 3,
    private val noResultBookTitle: String = "no-result-title"
) : ApiService {

    override suspend fun searchBooks(title: String): Response<BooksResponse> {
        TODO("Provide the return value")
    }

    override suspend fun searchBooksPagination(
        title: String,
        page: Int,
        size: Int
    ): BooksResponse {
        delay(delayMillis.milliseconds)

        if (failOnPage == page) {
            throw IOException("Simulated Error: unable to load data from page $page")
        }

        if (title == noResultBookTitle) {
            return BooksResponse(
                docs = emptyList(),
                documentationUrl = null,
                numFound = null,
                offset = null,
                q = null,
                start = null,
                numFoundExact = null
            )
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