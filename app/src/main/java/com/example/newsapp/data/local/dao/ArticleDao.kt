package com.example.newsapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.newsapp.data.local.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

/**
 * Règles d'accès aux données pour les articles.
 */
@Dao
interface ArticleDao {

    //Requete des articles enregistrés par ordre de publication décroissant */
    @Query("SELECT * FROM articles ORDER BY publishedAt DESC")
    fun observeArticles(): Flow<List<ArticleEntity>>

    //Requete d'un article par son URL */
    @Query("SELECT * FROM articles WHERE url = :url LIMIT 1")
    suspend fun getArticleByUrl(url: String): ArticleEntity?

    //Insertion d'article avec fonctionnalité de remplacement en cas de conflit */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    //Supression des articles enregistrés — appelé avant requete API. */
    @Query("DELETE FROM articles")
    suspend fun clearArticles()
}