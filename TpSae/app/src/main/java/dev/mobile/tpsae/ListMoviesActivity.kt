package dev.mobile.tpsae

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.mobile.tpsae.ui.ListMovieScreen
import dev.mobile.tpsae.ui.SearchScreen
import dev.mobile.tpsae.ui.theme.TpSaeTheme

class ListMoviesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TpSaeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ListMovieScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}