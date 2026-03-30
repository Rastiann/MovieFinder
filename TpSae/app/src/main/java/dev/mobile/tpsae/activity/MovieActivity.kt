package dev.mobile.tpsae.activity

import dev.mobile.tpsae.data.model.MovieItem
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.mobile.tpsae.ui.movie.MovieScreen
import dev.mobile.tpsae.ui.theme.TpSaeTheme
import kotlinx.serialization.json.Json

class MovieActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MOVIE: String = "MOVIE_DATA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val movie: MovieItem? = intent.getStringExtra(EXTRA_MOVIE)?.let {
            Json.decodeFromString<MovieItem>(it)
        }

        setContent {
            TpSaeTheme {
                MovieScreen(
                    close = { finish() },
                    movie = movie
                )
            }
        }
    }
}