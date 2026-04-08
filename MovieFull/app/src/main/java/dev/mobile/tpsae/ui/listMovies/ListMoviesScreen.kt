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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import dev.mobile.tpsae.R
import dev.mobile.tpsae.activity.MovieActivity
import dev.mobile.tpsae.data.model.MovieItem
import dev.mobile.tpsae.data.model.Search
import dev.mobile.tpsae.ui.SearchState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// ── Palette ──────────────────────────────────────────────────────────────────
private val BgDeep = Color(0xFF0D1117)
private val BgCard = Color(0xFF161B22)
private val AccentGreen = Color(0xFF00C030)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted = Color(0xFF8B949E)
private val Border = Color(0xFF30363D)
private val StarYellow = Color(0xFFFFC107)

@Composable
fun ListMovieScreen(
    search: Search?,
    modifier: Modifier,
    close: () -> Unit,
    listMoviesViewModel: ListMoviesViewModel = viewModel(factory = ListMoviesViewModel.Factory)
) {
    val uiState by listMoviesViewModel.uiState.collectAsStateWithLifecycle()
    val sortExpanded by listMoviesViewModel.sortExpanded.collectAsStateWithLifecycle()
    val sortLabel by listMoviesViewModel.sortLabel.collectAsStateWithLifecycle()
    val currentPage by listMoviesViewModel.currentPage.collectAsStateWithLifecycle()
    val maxPages by listMoviesViewModel.maxPages.collectAsStateWithLifecycle()
    
    val context = LocalContext.current

    LaunchedEffect(search) {
        if (search != null) {
            listMoviesViewModel.loadSearch(search)
        }
    }

    if (uiState is SearchState.Error) {
        val message = (uiState as SearchState.Error).message
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                TextButton(onClick = { close() }) {
                    Text("OK")
                }
            },
            title = { Text("Erreur") },
            text = { Text(message) }
        )
    }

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
                    Text(stringResource(R.string.search_title_activity), color = AccentGreen, fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            stringResource(R.string.list_title_activity),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        if (uiState is SearchState.Success) {
                            Text(
                                "Page $currentPage/$maxPages",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BgCard)
                                .border(1.dp, Border, RoundedCornerShape(8.dp))
                                .clickable { listMoviesViewModel.sortExpanded.value = true }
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
                            Text(stringResource(sortLabel.resId), color = TextPrimary, fontSize = 12.sp)
                            Icon(
                                Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { listMoviesViewModel.sortExpanded.value = false },
                            containerColor = BgCard
                        ) {
                            MovieSort.entries.forEach { sort ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(sort.resId), color = TextPrimary, fontSize = 13.sp) },
                                    onClick = {
                                        listMoviesViewModel.sortLabel.value = sort
                                        listMoviesViewModel.sortExpanded.value = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (uiState is SearchState.Success && maxPages > 1) {
                Surface(
                    color = BgDeep,
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth().border(1.dp, Border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { listMoviesViewModel.previousPage() },
                            enabled = currentPage > 1,
                            colors = ButtonDefaults.buttonColors(containerColor = BgCard, contentColor = TextPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null)
                            Text(stringResource(R.string.list_title_previous))
                        }

                        Text("Page $currentPage", color = TextPrimary, fontWeight = FontWeight.Bold)

                        Button(
                            onClick = { listMoviesViewModel.nextPage() },
                            enabled = currentPage < maxPages,
                            colors = ButtonDefaults.buttonColors(containerColor = BgCard, contentColor = TextPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(stringResource(R.string.list_title_next))
                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (uiState is SearchState.Success) {
                val movies = (uiState as SearchState.Success<List<MovieItem>>).data
                if (movies.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.list_no_result), color = TextMuted)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(movies) { movie ->
                            MovieCard(movie = movie, onClick = {
                                val intent = Intent(context, MovieActivity::class.java)
                                intent.putExtra(
                                    MovieActivity.EXTRA_MOVIE_ID,
                                    Json.encodeToString(movie.id)
                                )
                                context.startActivity(intent)
                            })
                        }
                    }
                }
            }

            if (uiState is SearchState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentGreen)
                }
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .background(Color.DarkGray)
        ) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${movie.posterPath}",
                contentDescription = movie.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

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
        }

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
                text = movie.releaseDate ?: "Date inconnue",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
