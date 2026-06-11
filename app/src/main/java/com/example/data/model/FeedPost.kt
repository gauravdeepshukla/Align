package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_posts")
data class FeedPost(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val authorHeadline: String,
    val authorCompany: String,
    val authorRole: String = "",
    val textContent: String,
    val imageType: String = "none", // e.g., "tech", "office", "achievement", "none"
    val imageUrl: String = "",
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val timestamp: String = "Just now",
    val achievementBadge: String = "", // If any, e.g. "Promotion", "New Venture", "Certification"
    val isCompanyPost: Boolean = false
)
