package com.example.newsapp.presentation.detail

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.newsapp.R
import com.example.newsapp.domain.model.Article
import androidx.core.net.toUri

/**
 * Ecran de détail d'un article.
 * Utilise le [NewsDetailViewModel] pour charger l'article.
 * @param articleUrl url de l'article à afficher
 * @param onBack action à effectuer lors du retour, voir [NewsNavHost]
 */
@Composable
fun NewsDetailScreen(
    articleUrl: String,
    onBack: () -> Unit,
    viewModel: NewsDetailViewModel = hiltViewModel(),
) {

    val article by viewModel.article.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    //Chargement de l'article depuis le ViewModel au lancement
    LaunchedEffect(articleUrl) {
        //Log.d("DEBUG", "article reçu : $article")
        viewModel.loadArticle(articleUrl)
    }

    NewsDetailContent(
        article = article,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onBack = onBack,
    )
}

/**
 * Contenu de l'écran de détail d'un article.
 * Est internal pour les tests
 * @param article article à afficher
 * @param isLoading indique si le chargement est en cours
 * @param errorMessage message d'erreur à afficher
 * @param onBack action à effectuer lors du retour, voir [NewsNavHost]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NewsDetailContent(
    article: Article?,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.article_detail)) },
                navigationIcon = {
                    //Bouton de retour vers la liste
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
        //Affichage du chargement, de l'erreur ou de l'article
    ) { innerPadding ->
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(32.dp),
            )

            errorMessage != null -> Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp),
            )

            article != null -> ArticleDetail(
                article = article,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}

/**
 *  Contenu détaillé de l'article
 *  Affichage de l'image, du titre, de l'auteur et de la description s'ils existent
 *  @param article article à afficher
 */
@Composable
private fun ArticleDetail(
    article: Article,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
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
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = article.sourceName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = article.title,
            style = MaterialTheme.typography.headlineSmall,
        )

        article.author?.let { author ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.by_author, author),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        article.description?.let { description ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        //Bouton de renvoi vers le navigateur pour l'article complet
        Button(
            onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, article.url.toUri()))
            },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(stringResource(R.string.read_full_article))
        }
    }
}
