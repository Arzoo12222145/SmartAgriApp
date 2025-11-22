package com.example.smartagri2

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Crop(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val disease: String,
    val suggestion: String,
    val timestamp: Long
)