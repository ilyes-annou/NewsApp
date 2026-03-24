package com.example.newsapp.presentation.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.usecase.GetArticleByUrlUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel pour le détail d'un article.
 * Utilise le [GetArticleByUrlUseCase] pour charger l'article.
 */
@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    private val getArticleByUrl: GetArticleByUrlUseCase,
) : ViewModel() {

    private val _article = MutableStateFlow<Article?>(null)
    val article: StateFlow<Article?> = _article.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     *Chargement de l'article depuis le UseCase
     */
    fun loadArticle(url: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = getArticleByUrl(url)
            Log.d("DEBUG", "loadArticle url='$url' result=$result")
            _isLoading.value = false
            if (result != null) {
                _article.value = result
            } else {
                _errorMessage.value = "Article not found."
            }
        }
    }
}
