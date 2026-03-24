package com.example.newsapp.data.remote.dto

import com.example.newsapp.data.local.entity.ArticleEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Responses envoyées par NewsAPI
 */

@Serializable
data class NewsResponseDto(
    @SerialName("status") val status: String,
    @SerialName("totalResults") val totalResults: Int = 0,
    @SerialName("articles") val articles: List<ArticleDto> = emptyList(),
)

@Serializable
data class ArticleDto(
    @SerialName("source") val source: SourceDto,
    @SerialName("author") val author: String? = null,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("url") val url: String,
    @SerialName("urlToImage") val urlToImage: String? = null,
    @SerialName("publishedAt") val publishedAt: String,
    @SerialName("content") val content: String? = null,
){
    //Conversion en entité Room
    fun toEntity(): ArticleEntity = ArticleEntity(
        url = url,
        sourceName = source.name,
        author = author,
        title = title,
        description = description,
        urlToImage = urlToImage,
        publishedAt = publishedAt,
        content = content,
    )
}

@Serializable
data class SourceDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String,
)
