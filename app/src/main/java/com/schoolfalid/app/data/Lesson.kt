package com.schoolfalid.app.data

data class Lesson(
    val subject: String,
    val start: String,
    val end: String,
    val dz: Boolean = false,
    val kr: Boolean = false,
    val type: String = "school" // "school" | "after"
)
