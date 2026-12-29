package com.rezalaki.cleanmvi.data.model.book


import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import com.rezalaki.cleanmvi.domain.model.BookDomain

@Keep
@Parcelize
data class BooksResponse(
    @SerializedName("docs") val docs: List<Doc>,
    @SerializedName("documentation_url") val documentationUrl: String?,
    @SerializedName("num_found") val numFound: Int?,
    @SerializedName("numFoundExact") val numFoundExact: Boolean?,
    @SerializedName("offset") val offset: Int?,
    @SerializedName("q") val q: String?,
    @SerializedName("start") val start: Int?
) : Parcelable {
    @Keep
    @Parcelize
    data class Doc(
        @SerializedName("author_key") val authorKey: List<String?>?,
        @SerializedName("author_name") val authorName: List<String?>?,
        @SerializedName("cover_height") val coverHeight: Int?,
        @SerializedName("cover_i") val coverI: Int,
        @SerializedName("cover_width") val coverWidth: Int?,
        @SerializedName("ebook_access") val ebookAccess: String?,
        @SerializedName("edition_count") val editionCount: Int?,
        @SerializedName("first_publish_year") val firstPublishYear: Int?,
        @SerializedName("has_fulltext") val hasFulltext: Boolean?,
        @SerializedName("ia") val ia: List<String?>?,
        @SerializedName("ia_collection") val iaCollection: List<String?>?,
        @SerializedName("key") val key: String?,
        @SerializedName("language") val language: List<String?>?,
        @SerializedName("public_scan_b") val publicScanB: Boolean?,
        @SerializedName("title") val title: String?
    ) : Parcelable
}

