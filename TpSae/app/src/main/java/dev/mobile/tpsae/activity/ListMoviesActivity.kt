package dev.mobile.tpsae.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mobile.tpsae.activity.MovieActivity.Companion.EXTRA_MOVIE
import dev.mobile.tpsae.data.model.MovieItem
import dev.mobile.tpsae.data.model.Search
import dev.mobile.tpsae.ui.listMovies.ListMovieScreen
import dev.mobile.tpsae.ui.theme.TpSaeTheme
import kotlinx.serialization.json.Json

class ListMoviesActivity : ComponentActivity() {

    companion object {
        const val EXTRA_SEARCH: String = "SEARCH_DATA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val search: Search? = intent.getStringExtra(EXTRA_SEARCH)?.let {
            Json.decodeFromString<Search>(it)
        }

        setContent {
            TpSaeTheme {
                Scaffold(modifier = Modifier.Companion.fillMaxSize()) { innerPadding ->
                    ListMovieScreen(
                        search = search,
                        modifier = Modifier.Companion.padding(innerPadding),
                        close = {
                            finish()
                        }
                    )
                }
            }
        }
    }
}