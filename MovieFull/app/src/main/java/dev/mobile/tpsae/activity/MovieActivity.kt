package dev.mobile.tpsae.activity

import dev.mobile.tpsae.data.model.MovieItem
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.mobile.tpsae.ui.movie.MovieScreen
import dev.mobile.tpsae.ui.theme.LetterBoxTheme
import kotlinx.serialization.json.Json

class MovieActivity : ComponentActivity() {

    companion object {
        const val EXTRA_MOVIE_ID: String = "MOVIE_DATA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val movieId : Int? = intent.getStringExtra(EXTRA_MOVIE_ID)?.let {
            Json.decodeFromString<Int>(it)
        }

        setContent {
            LetterBoxTheme {
                MovieScreen(
                    close = { finish() },
                    movieId = movieId
                )
            }
        }
    }
}