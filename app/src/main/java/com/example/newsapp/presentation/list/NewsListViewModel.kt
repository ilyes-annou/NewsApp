package com.example.newsapp.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.usecase.GetTopHeadlinesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel pour la liste des articles.
 * Utilise le [GetTopHeadlinesUseCase] pour charger les articles.
 */
@HiltViewModel
class NewsListViewModel @Inject constructor(
    private val getTopHeadlines: GetTopHeadlinesUseCase,
) : ViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    // Chargement des articles au lancement
    init {
        loadHeadlines()
    }

    /**
     *Rafraîchissement des articles
     */
    fun refresh() {
        loadHeadlines()
    }

    /**
     *Chargement des articles depuis le UseCase
     */
    private fun loadHeadlines() {
        val language = Locale.getDefault().language
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = ""

            getTopHeadlines(language)
                .catch { throwable ->
                    _isLoading.value = false
                    _errorMessage.value = throwable.message ?: "Unknown error"
                }
                .collect { articles ->
                    _isLoading.value = false
                    if (articles.isEmpty()) {
                        _errorMessage.value = "No articles available."
                    } else {
                        _articles.value = articles
                    }
                }
        }
    }
}
