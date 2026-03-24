package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.Article
import com.example.newsapp.data.repository.NewsRepositoryImpl
import kotlinx.coroutines.flow.Flow

/**
 * Contrat d'accès aux données de l'API.
 * Implémenté par [NewsRepositoryImpl].
 */
interface NewsRepository {

    /**
     * Retorune un [Flow] d'articles enregitrés localement puis met à jour la liste.
     * @param language code du langage en 2 lettres.
     */
    fun getTopHeadlines(language: String): Flow<List<Article>>

    /**
     *Retrouve un article par son URL.
     * @param url url de l'article
     */
    suspend fun getArticleByUrl(url: String): Article?
}
