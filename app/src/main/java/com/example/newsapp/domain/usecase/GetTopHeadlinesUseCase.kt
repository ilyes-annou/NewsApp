package com.example.newsapp.domain.usecase

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Première fonctionnalité de l'app: récuperation des articles à la une
 */
class GetTopHeadlinesUseCase
@Inject constructor(private val repository: NewsRepository)
{
    //Liste fournie par NewsApi
    private val supportedLanguages = setOf("ar", "de", "en", "es", "fr", "he", "it", "nl", "no", "pt", "ru", "sv", "ud", "zh")

    //Si la langue n'est pas supportée, on prend l'anglais par défaut
    operator fun invoke(language: String): Flow<List<Article>> {
        val safeLanguage = if (language in supportedLanguages) language else "en"
        return repository.getTopHeadlines(safeLanguage)
    }
}
