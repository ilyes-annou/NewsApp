package com.example.newsapp.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.newsapp.data.local.NewsDatabase
import com.example.newsapp.data.local.entity.ArticleEntity
import junit.framework.TestCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private lateinit var database: NewsDatabase
    private lateinit var dao: ArticleDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NewsDatabase::class.java,
        )
            .allowMainThreadQueries()
            .build()
        dao = database.articleDao()
    }

    @After
    fun reset() {
        database.close()
    }

    @Test
    fun insertArticles_and_observeArticles_emits_inserted_list() = runTest {
        val articles =
            listOf(fakeEntity("https://example.com/1"), fakeEntity("https://example.com/2"))

        dao.insertArticles(articles)

        val result = dao.observeArticles().first()
        TestCase.assertEquals(2, result.size)
    }

    @Test
    fun observeArticles_orders_by_publishedAt_descending() = runTest {
        dao.insertArticles(
            listOf(
                fakeEntity("https://example.com/old", publishedAt = "2026-01-01T00:00:00Z"),
                fakeEntity("https://example.com/new", publishedAt = "2026-03-01T00:00:00Z"),
            )
        )

        val result = dao.observeArticles().first()

        TestCase.assertEquals("https://example.com/new", result[0].url)
        TestCase.assertEquals("https://example.com/old", result[1].url)
    }

    @Test
    fun insertArticles_replaces_on_conflict() = runTest {
        val original = fakeEntity("https://example.com/1", title = "Original")
        val updated = fakeEntity("https://example.com/1", title = "Updated")

        dao.insertArticles(listOf(original))
        dao.insertArticles(listOf(updated))

        val result = dao.observeArticles().first()
        TestCase.assertEquals(1, result.size)
        TestCase.assertEquals("Updated", result[0].title)
    }

    @Test
    fun clearArticles_empties_the_table() = runTest {
        dao.insertArticles(listOf(fakeEntity("https://example.com/1")))

        dao.clearArticles()

        val result = dao.observeArticles().first()
        TestCase.assertTrue(result.isEmpty())
    }

    @Test
    fun getArticleByUrl_returns_correct_entity() = runTest {
        val entity = fakeEntity("https://example.com/target")
        dao.insertArticles(listOf(entity))

        val result = dao.getArticleByUrl("https://example.com/target")

        TestCase.assertNotNull(result)
        TestCase.assertEquals("https://example.com/target", result?.url)
    }

    @Test
    fun getArticleByUrl_returns_null_when_not_found() = runTest {
        val result = dao.getArticleByUrl("https://example.com/none")

        TestCase.assertNull(result)
    }

    @Test
    fun observeArticles_re_emits_after_insert() = runTest {
        val emissions = mutableListOf<List<ArticleEntity>>()
        val job = launch {
            dao.observeArticles().take(2).toList(emissions)
        }

        dao.insertArticles(listOf(fakeEntity("https://example.com/1")))
        job.join()

        TestCase.assertEquals(2, emissions.size)
        TestCase.assertTrue(emissions[0].isEmpty())
        TestCase.assertEquals(1, emissions[1].size)
    }

    private fun fakeEntity(
        url: String,
        title: String = "Test Title",
        publishedAt: String = "2026-01-01T00:00:00Z",
    ) = ArticleEntity(
        url = url,
        sourceName = "Test Source",
        author = null,
        title = title,
        description = null,
        urlToImage = null,
        publishedAt = publishedAt,
        content = null,
    )
}