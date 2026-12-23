package com.example.data.remote

import java.util.UUID

data class TextImprovement(
    val id: String = UUID.randomUUID().toString(),
    val category: String, // "Poetischer", "Flüssigkeit", "Ausdruck", "Grammatik"
    val originalText: String,
    val suggestedText: String,
    val reasoning: String
)

