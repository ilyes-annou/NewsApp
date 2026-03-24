package com.example.newsapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp


/**
 * Annotation de base de Hilt pour l'injection de dépendances.
 */
@HiltAndroidApp
class NewsApplication : Application()
