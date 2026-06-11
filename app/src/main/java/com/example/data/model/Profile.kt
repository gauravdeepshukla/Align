package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val headline: String,
    val company: String,
    val bio: String,
    val imageUrl: String, // Can contain a local avatar shape color/icon mapping or query since we don't have internet image assets
    val verified: Boolean = false,
    val skills: String, // Comma-separated or JSON list of skills
    val isMentor: Boolean = false,
    val matchStatus: Int = 0, // 0 = unswiped, 1 = connected (liked/match), 2 = ignored (passed)
    val isIncomingLike: Boolean = false, // True if they liked us, so swipe right triggers instantaneous match!
    val endorsements: String = "", // Comma-separated skill mapping showing endorsement statistics
    val companyRole: String = "", // CEO, Team Lead, Product Specialist, etc.
    val customIcebreakers: String = "", // Generated AI icebreaker questions cache
    val gender: String = "Not Specified",
    val age: Int = 25,
    val interests: String = "",
    val dislikes: String = "",
    val city: String = "",
    val country: String = "",
    val area: String = "",
    val email: String = "",
    val resumeUrl: String = "",
    val resumeName: String = ""
)
