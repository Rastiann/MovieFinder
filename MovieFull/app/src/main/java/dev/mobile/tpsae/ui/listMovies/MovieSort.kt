package dev.mobile.tpsae.ui.listMovies

import androidx.compose.ui.res.stringResource
import dev.mobile.tpsae.R

enum class MovieSort(val resId: Int) {

    // Je créer un objet POPULARITY et dedans la valeur
    // resId vaut la string correspondante (c'est un id unique)
    POPULARITY(R.string.sort_popularity),
    RATING(R.string.sort_rating),
    DATE(R.string.sort_date),
    TITLE(R.string.sort_title)
}