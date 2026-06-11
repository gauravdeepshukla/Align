package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jobs")
data class Job(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val company: String,
    val location: String,
    val salary: String,
    val matchScore: Int, // e.g., 96 for 96% Match
    val skillsRequired: String, // Comma separated
    val description: String,
    val isApplied: Boolean = false
)
