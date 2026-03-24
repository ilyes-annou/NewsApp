# NewsApp

Application Android affichant les actualités à la une dans la langue du téléphone, développée avec la stack moderne Android.

---

## Stack technique

| Couche | Technologie            |
|---|------------------------|
| UI | Jetpack Compose + Material |
| Architecture | Clean Architecture + MVVM |
| Injection | Hilt                   |
| Réseau | Ktor                   |
| Cache local | Room                   |
| Réactivité | Flow + Coroutines |
| Images | Coil                   |
| Navigation | Navigation Compose     |
| Tests unitaires | JUnit + MockK   |
| Tests UI |  Compose Testing |

---

## Architecture

Le projet suit la Clean Architecture :

```
app/
└── src/main/kotlin/com/newsapp/
    ├── core/
    │   └── di/              # Modules Hilt (Network, Database, App)
    │
    ├── data/
    │   ├── remote/
    │   │   ├── api/         # NewsApiService (Ktor)
    │   │   └── dto/         # DTOs de désérialisation (kotlinx.serialization)
    │   ├── local/
    │   │   ├── dao/         # ArticleDao (Room)
    │   │   ├── entity/      # ArticleEntity
    │   │   └── NewsDatabase
    │   └── repository/
    │       └── NewsRepositoryImpl.kt
    │
    ├── domain/
    │   ├── model/
    │   ├── repository/      # NewsRepository (interface contrat)
    │   └── usecase/         # GetTopHeadlinesUseCase, GetArticleByUrlUseCase
    │
    └── presentation/
        ├── NewsNavHost.kt   # Navigation Compose
        ├── news/list/       # NewsListScreen + ViewModel 
        └── news/detail/     # NewsDetailScreen + ViewModel 
```

### Flux de données

1. Le `Flow` émet d'abord le cache local (Room)
2. Un appel réseau rafraîchit la base en arrière-plan
3. Room réémet automatiquement la liste mise à jour


---

## Configuration

### 1. Clé API

Créer `local.properties` à la racine du projet :

```properties
NEWS_API_KEY=your_key_here
```

Puis dans `build.gradle.kts` (déjà configuré) :

```kotlin
buildConfigField("String", "NEWS_API_KEY", localProperties["NEWS_API_KEY"].toString())
```


### 2. Langue

La langue est automatiquement détectée via `Locale.getDefault().language`.  
L'UI de l'app est disponible en anglais et en français.  
Si la langue du téléphone n'est pas supportée par NewsAPI, l'application bascule sur `"en"` (géré dans `GetTopHeadlinesUseCase`).

Langues supportées par NewsAPI : `ar, de, en, es, fr, he, it, nl, no, pt, ru, sv, ud, zh`

---


### Couverture des tests

| Classe | Type | Scénarios couverts |
|---|---|---|
| `GetTopHeadlinesUseCase` | Unitaire | langue supportée, fallback "en", langue vide, langue en majuscules, toutes langues |
| `GetArticleByUrlUseCase` | Unitaire | article trouvé, article manquant |
| `NewsListViewModel` | Unitaire | articles chargés, liste vide, exception, refresh |
| `NewsDetailViewModel` | Unitaire | état initial, article trouvé, article manquant, double appel, exception |
| `NewsRepositoryImpl` | Unitaire | cache émis, refresh réseau, erreur réseau silencieuse, filtrage titres/urls vides, cache non écrasé si vide, double appel |
| `ArticleDto` | Unitaire | mapping vers Entity, champs nullables |
| `ArticleEntity` | Unitaire | mapping vers Domain |
| `NewsApiService` | Intégration | réponse 200, paramètres envoyés, erreur 401, JSON malformé, liste vide |
| `ArticleDao` | Intégration | insert + observe, ordre par date, remplacement sur conflit, suppression, getByUrl, ré-émission après insert |
| `NewsListScreen` | Compose UI | loading, titre affiché, source affichée, erreur + retry, click article |
| `NewsDetailScreen` | Compose UI | loading, titre, source, description, bouton lecture, erreur, bouton retour |
| `NewsNavHost` | Compose UI | écran initial, navigation vers détail, retour vers liste |

---

## Décisions techniques notables


### Pourquoi MVVM ?
Le ViewModel expose plusieurs `StateFlow` indépendants (`articles`, `isLoading`, `errorMessage`) et des méthodes publiques directes. La vue observe chaque état séparément via `collectAsStateWithLifecycle()`, ce qui rend le flux de données explicite et facile à lire.


### Stratégie offline-first
`onStart { refreshCache() }` permet d'émettre le cache **avant** l'appel réseau. L'UI s'affiche immédiatement avec les données locales, puis se met à jour silencieusement. Les erreurs réseau sont absorbées : l'utilisateur voit toujours des données.

### Problèmes rencontrés
 - Dans leur documentation NewsAPI nous disent qu'il est possible de faire des requetes sur l'endpoint top-headlines/ tout en choisissant la langue ou le pays de provenance des articles, 
en vérité cet endpoint ne renvoie que des articles des US ou en anglais. Pour contourner ce problème nous passons par l'endpoint everything/ qui lui donne des résultats lorsque on demande un langage en particulier mais il requiert une requête, celle ci a été définie en dur sur "france" .
 - Les test de `NewsDetailViewModelTest` ne passent pas et renvoient une erreur `SLF4J(W): No SLF4J providers were found.` que nous avons pas pu résoudre.




---

## Améliorations possibles

- Filtre par catégorie / source
- Barre de recherhce
- Notifications push pour les breaking news
- Mode sombre forcé (déjà supporté via Material 3 dynamic color)
- CI/CD avec GitHub Actions
