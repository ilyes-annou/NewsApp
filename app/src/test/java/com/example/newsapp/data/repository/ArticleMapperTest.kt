package com.example.newsapp.data.repository


import com.example.newsapp.data.local.entity.ArticleEntity
import com.example.newsapp.data.remote.dto.ArticleDto
import com.example.newsapp.data.remote.dto.SourceDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArticleMapperTest {

    @Test
    fun `ArticleDto toEntity maps all fields correctly`() {
        val dto = ArticleDto(
            source = SourceDto(id = "bbc", name = "BBC News"),
            author = "John Doe",
            title = "Breaking News",
            description = "A description",
            url = "https://bbc.com/article",
            urlToImage = "https://bbc.com/image.jpg",
            publishedAt = "2024-06-01T12:00:00Z",
            content = "Full content here",
        )

        val entity = dto.toEntity()

        assertEquals(dto.url, entity.url)
        assertEquals(dto.source.name, entity.sourceName)
        assertEquals(dto.author, entity.author)
        assertEquals(dto.title, entity.title)
        assertEquals(dto.description, entity.description)
        assertEquals(dto.urlToImage, entity.urlToImage)
        assertEquals(dto.publishedAt, entity.publishedAt)
        assertEquals(dto.content, entity.content)
    }

    @Test
    fun `ArticleDto toEntity handles nullable fields`() {
        val dto = ArticleDto(
            source = SourceDto(id = null, name = "Source"),
            author = null,
            title = "Title",
            description = null,
            url = "https://example.com",
            urlToImage = null,
            publishedAt = "2024-01-01T00:00:00Z",
            content = null,
        )

        val entity = dto.toEntity()

        assertNull(entity.author)
        assertNull(entity.description)
        assertNull(entity.urlToImage)
        assertNull(entity.content)
    }

    @Test
    fun `ArticleEntity toDomain maps all fields correctly`() {
        val entity = ArticleEntity(
            url = "https://example.com/",
            sourceName = "Test Name",
            author = "Test Author",
            title = "Test Title",
            description = "Test Description",
            urlToImage = "https://example.com/test.jpg",
            publishedAt = "2026-01-01T00:00:00Z",
            content = "Test Content",
        )

        val domain = entity.toDomain()

        assertEquals(entity.url, domain.url)
        assertEquals(entity.sourceName, domain.sourceName)
        assertEquals(entity.author, domain.author)
        assertEquals(entity.title, domain.title)
        assertEquals(entity.description, domain.description)
        assertEquals(entity.urlToImage, domain.urlToImage)
        assertEquals(entity.publishedAt, domain.publishedAt)
        assertEquals(entity.content, domain.content)
    }
}
