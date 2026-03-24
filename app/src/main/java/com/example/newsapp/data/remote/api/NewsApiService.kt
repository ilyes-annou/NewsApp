package com.example.newsapp.data.remote.api

import com.example.newsapp.data.remote.dto.NewsResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import javax.inject.Inject

/**
 * Récuperation des données API via Ktor
 */
class NewsApiService @Inject constructor(
    private val httpClient: HttpClient,
) {

    /**
     * Requetes des infos à la une pour le langage de l'appareil
     * La recherche est bloquée sur "france" car il faut un paramètre de recherche
     * @param language code du langage en 2 lettres. Exemple : "fr", "en".
     * @param pageSize Nombre max de résultats (max 100).
     */
    suspend fun getTopHeadlines(
        language: String,
        pageSize: Int = 20,
    ): NewsResponseDto = httpClient.get("everything") {
        parameter("q", "france")
        parameter("language", language)
        parameter("pageSize", pageSize)
    }.body()
}
