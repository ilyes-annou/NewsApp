package com.example.newsapp.data.repository

import com.example.newsapp.data.remote.api.NewsApiService
import com.example.newsapp.data.local.dao.ArticleDao
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Implémentation de [NewsRepository] suivant une stratégie "cache first".
 *
 * 1. Le [Flow] envoie premierement le cache local actuel via [onStart].
 * 2. Un appel réseau rafraîchit le cache en arrière-plan.
 * 3. Le collecteur du [Flow] de Room envoie automatiquement la liste mise à jour.
 */
class NewsRepositoryImpl @Inject constructor(
    private val apiService: NewsApiService,
    private val articleDao: ArticleDao,
) : NewsRepository {

    /**
     *Récupère les actualités à la une puis Déclenche une mise à jour du cache
     */
    override fun getTopHeadlines(language: String): Flow<List<Article>> =
        articleDao.observeArticles()
            .map { entities -> entities.map { it.toDomain() } }
            .onStart { refreshCache(language) }

    /**
     * Récupère un article depuis le cache local via son URL
     */
    override suspend fun getArticleByUrl(url: String): Article? =
        withContext(Dispatchers.IO) {
            articleDao.getArticleByUrl(url)?.toDomain()
        }

    /**
     *Rafraîchit le cache local en appelant l'API et en mettant à jour la base de données
     */
    private suspend fun refreshCache(language: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val response = apiService.getTopHeadlines(language)
                val entities = response.articles
                    .filter { it.title.isNotBlank() && it.url.isNotBlank() }
                    .map { it.toEntity() }
                articleDao.clearArticles()
                articleDao.insertArticles(entities)
            }
        }
    }
}
