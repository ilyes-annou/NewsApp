package com.example.newsapp.domain.usecase

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import javax.inject.Inject


/**
 * Deuxième fonctionnalité de l'app: affichage de l'article choisi
 */
class GetArticleByUrlUseCase
@Inject constructor(private val repository: NewsRepository) {

    suspend operator fun invoke(url: String): Article? {
        return repository.getArticleByUrl(url)
    }
}
