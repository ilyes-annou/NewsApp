package com.example.newsapp.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.newsapp.presentation.detail.NewsDetailScreen
import com.example.newsapp.presentation.list.NewsListScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

private object Routes {
    const val NEWS_LIST = "newsList"
    const val NEWS_DETAIL = "newsDetail/{url}"
    fun newsDetail(url: String): String {
        val encoded = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
        return "newsDetail/$encoded"
    }
}

/**
 * Graphe de Navigation:
 * - liste des articles (envoie l'URL de l'article)
 * - détail d'un article (reçoit l'URL et affiche le bon article)
 */
@Composable
fun NewsNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.NEWS_LIST,
    ) {
        composable(Routes.NEWS_LIST) {
            NewsListScreen(
                onArticleClick = { url ->
                    navController.navigate(Routes.newsDetail(url))
                },
            )
        }

        composable(
            route = Routes.NEWS_DETAIL,
            arguments = listOf(navArgument("url") { type = NavType.StringType }),
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("url").orEmpty()
            val url = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())
            NewsDetailScreen(
                articleUrl = url,
                onBack = { navController.popBackStack() },
            )
        }
    }
}