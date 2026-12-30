package com.rezalaki.cleanmvi.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.rezalaki.cleanmvi.data.model.comment.CommentEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface CommentsDao {

    @Insert
    suspend fun insertComment(comment: CommentEntity)


    @Delete
    suspend fun deleteComment(comment: CommentEntity)

    @Query("SELECT * FROM t_comments WHERE bookId = :bookId ORDER BY id DESC")
    fun getComments(bookId: Int): Flow<List<CommentEntity>>

}