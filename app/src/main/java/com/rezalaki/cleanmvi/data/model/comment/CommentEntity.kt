package com.rezalaki.cleanmvi.data.model.comment

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "t_comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val body: String,
    val bookId: Int,
    val time: String,
)
