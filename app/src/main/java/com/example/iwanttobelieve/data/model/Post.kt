package com.example.iwanttobelieve.data.model

import com.google.firebase.Timestamp

data class Post(
    val id: String? = null,
    val authorUid: String = "",
    val authorName: String = "",
    val description: String = "",
    val timestamp: Timestamp? = null,
    val imageUrl: String? = null
)
