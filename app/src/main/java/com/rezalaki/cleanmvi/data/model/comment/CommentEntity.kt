package com.rezalaki.cleanmvi.data.model.comment

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize


@Entity(tableName = "t_comments")
@Parcelize
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val body: String,
    val bookId: Int,
    val time: String,
): Parcelable
