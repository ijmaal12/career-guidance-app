package com.example.backend

data class AssessmentQuestion(
    val id: String,
    val question: String,
    val options: List<String>
)