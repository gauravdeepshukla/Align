package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companies")
data class Company(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val industry: String,
    val headquarters: String,
    val employeesCount: Int,
    val about: String,
    val website: String,
    val isFollowed: Boolean = false,
    val logoAccentColorHex: String = "#3B82F6", // Branding color
    val verifiedLogo: Boolean = true
)
