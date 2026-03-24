package com.example.newsapp.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.newsapp.domain.model.Article
import com.example.newsapp.R
import com.example.newsapp.ui.theme.NewsAppTheme

/**
 *Ecran de liste des articles.
 * Utilise le [NewsListViewModel] pour charger les articles.
 * @param onArticleClick action à effectuer lors du clic sur un article, voir [NewsNavHost]
 */
@Composable
fun NewsListScreen(
    onArticleClick: (url: String) -> Unit,
    viewModel: NewsListViewModel = hiltViewModel(),
) {

    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    NewsListContent(
        articles = articles,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onArticleClick = onArticleClick,
        onRefresh = viewModel::refresh,
    )
}

/**
 * Contenu de l'écran de liste des articles.
 * Est internal pour les tests
 * @param articles liste des articles à afficher
 * @param isLoading indique si le chargement est en cours
 * @param errorMessage message d'erreur à afficher
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewsListContent(
    articles: List<Article>,
    isLoading: Boolean,
    errorMessage: String?,
    onArticleClick: (url: String) -> Unit,
    onRefresh: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.top_headlines)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            //Affichage du chargement, de l'erreur ou de la liste des articles
            when {
                isLoading && articles.isEmpty() -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )

                errorMessage != null && articles.isEmpty() -> ErrorContent(
                    message = errorMessage,
                    onRetry = onRefresh,
                )

                else -> PullToRefreshBox(
                    isRefreshing = isLoading,
                    onRefresh = onRefresh,
                ) {
                    ArticleList(
                        articles = articles,
                        onArticleClick = onArticleClick,
                    )
                }
            }
        }
    }
}

/**
 * Liste des articles
 * @param articles liste des articles à afficher
 * @param onArticleClick action à effectuer lors du clic sur un article
 */
@Composable
private fun ArticleList(
    articles: List<Article>,
    onArticleClick: (url: String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = articles, key = { it.url }) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article.url) },
            )
        }
    }
}

/**
 * Carte d'un article
 * Test tag est utile lors des tests
 * @param article article à afficher
 * @param onClick action à effectuer lors du clic sur l'article
 */
@Composable
private fun ArticleCard(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.testTag("article_card")
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            article.urlToImage?.let { imageUrl ->
                AsyncImage(
                    model = imageUrl,
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.medium),
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = article.sourceName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/**
 * Affichage d'un message d'erreur
 * @param message message à afficher
 * @param onRetry action à effectuer lors du clic sur le bouton "Réessayer"
 */
@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun NewsListPreview() {
    NewsAppTheme {
        NewsListContent(
            articles = listOf(
                Article(
                    url = "https://example.com/1",
                    sourceName = "Le Monde",
                    author = null,
                    title = "A la une",
                    description = null,
                    urlToImage = null,
                    publishedAt = "2026-01-01T10:00:00Z",
                    content = null,
                ),
            ),
            isLoading = false,
            errorMessage = null,
            onArticleClick = {},
            onRefresh = {},
        )
    }
}
