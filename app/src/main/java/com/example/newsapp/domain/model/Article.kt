package com.example.newsapp.domain.model

/**
 * Classe représentant un Article
 */
data class Article(
    val url: String,
    val sourceName: String,
    val author: String?,
    val title: String,
    val description: String?,
    val urlToImage: String?,
    val publishedAt: String,
    val content: String?,
)
