package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.FeedPost
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedPostDao {
    @Query("SELECT * FROM feed_posts ORDER BY id DESC")
    fun getAllFeedPosts(): Flow<List<FeedPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPosts(posts: List<FeedPost>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPost(post: FeedPost)

    @Update
    suspend fun updateFeedPost(post: FeedPost)

    @Query("DELETE FROM feed_posts")
    suspend fun clearAll()
}
