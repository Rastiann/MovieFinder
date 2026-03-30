package dev.mobile.tpsae.ui.listMovies

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mobile.tpsae.activity.MovieActivity
import dev.mobile.tpsae.data.model.MovieItem
import dev.mobile.tpsae.data.model.MoviesData
import dev.mobile.tpsae.ui.search.SearchViewModel
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

// ── Palette ──────────────────────────────────────────────────────────────────
private val BgDeep = Color(0xFF0D1117)
private val BgCard = Color(0xFF161B22)
private val AccentGreen = Color(0xFF00C030)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted = Color(0xFF8B949E)
private val Border = Color(0xFF30363D)
private val StarYellow = Color(0xFFFFC107)

// ── Données fictives pour prévisualiser le design ────────────────────────────


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListMovieScreen(
    modifier: Modifier,
    close: () -> Unit,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var sortExpanded by remember { mutableStateOf(false) }
    var sortLabel by remember { mutableStateOf("Popularité") }
    val context = LocalContext.current


    Scaffold(
        containerColor = BgDeep,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgDeep)
                    .padding(horizontal = 20.dp)
                    .padding(top = 56.dp, bottom = 12.dp)
            ) {
                // breadcrumb
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = AccentGreen,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { close() }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Recherche", color = AccentGreen, fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Résultats",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            "${MoviesData.movies.size} films trouvés",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                    // Sort dropdown
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BgCard)
                                .border(1.dp, Border, RoundedCornerShape(8.dp))
                                .clickable { sortExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(sortLabel, color = TextPrimary, fontSize = 12.sp)
                            Icon(
                                Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false },
                            containerColor = BgCard
                        ) {
                            listOf("Popularité", "Note", "Date", "Titre").forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt, color = TextPrimary, fontSize = 13.sp) },
                                    onClick = { sortLabel = opt; sortExpanded = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(MoviesData.movies) { movie ->
                MovieCard(movie = movie, onClick = {
                    val editIntent = Intent(context, MovieActivity::class.java)
                    editIntent.putExtra(MovieActivity.EXTRA_MOVIE, Json.encodeToString(movie))
                    context.startActivity(editIntent)
                })
            }
        }
    }
}

@Composable
fun MovieCard(movie: MovieItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .border(1.dp, Border, RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        // Affiche (placeholder coloré — remplacer par AsyncImage coil)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.35f)
                    .align(Alignment.BottomCenter)
            )
            // Badge note
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC000000))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = StarYellow,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    "%.1f".format(movie.voteAverage),
                    color = TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Icône play (placeholder image)
            Icon(
                Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.2f),
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
            )
        }

        // Infos
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = movie.title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = movie.releaseDate,
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
