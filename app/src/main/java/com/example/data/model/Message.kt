package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long, // Matches Profile.id
    val sender: String, // "user" or "contact"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
