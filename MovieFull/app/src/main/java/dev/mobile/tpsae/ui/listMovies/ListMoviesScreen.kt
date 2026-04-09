package dev.mobile.tpsae.ui.listMovies

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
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

    // Charge les films correspondant à la recherche une seule fois à la création de la page (uniquement quand on vient de searchActivity)
    LaunchedEffect(search) {
        if (search != null) {
            listMoviesViewModel.loadSearch(search)
        }
    }

    // Pop up d'error si SearchState.Error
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp)
                    .padding(top = 56.dp, bottom = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { close() }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.search_title_activity),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.list_title_activity),
                            style = MaterialTheme.typography.headlineLarge,
                            fontSize = 28.sp, // Overriding slightly for this screen
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (uiState is SearchState.Success) {
                            Text(
                                text = "Page $currentPage/$maxPages",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { listMoviesViewModel.sortExpanded.value = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(sortLabel.resId),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp
                            )
                            Icon(
                                Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { listMoviesViewModel.sortExpanded.value = false },
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            MovieSort.entries.forEach { sort ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(sort.resId),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp
                                        )
                                    },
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
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (uiState is SearchState.Success) {
                val movies = (uiState as SearchState.Success<List<MovieItem>>).data
                if (movies.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.list_no_result),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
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

                        if (maxPages > 1) {
                            item(span = { GridItemSpan(2) }) {
                                Spacer(Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(
                                            0.5.dp,
                                            MaterialTheme.colorScheme.outline,
                                            RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = { listMoviesViewModel.previousPage() },
                                            enabled = currentPage > 1,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.background,
                                                contentColor = MaterialTheme.colorScheme.onBackground
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null)
                                            Text(stringResource(R.string.list_title_previous))
                                        }

                                        Text(
                                            text = "Page $currentPage",
                                            color = MaterialTheme.colorScheme.onBackground,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Button(
                                            onClick = { listMoviesViewModel.nextPage() },
                                            enabled = currentPage < maxPages,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.background,
                                                contentColor = MaterialTheme.colorScheme.onBackground
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(stringResource(R.string.list_title_next))
                                            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(32.dp))
                            }
                        }
                    }
                }
            }

            // Le rond du Loading si SearchState.Loading
            if (uiState is SearchState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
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
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(10.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "%.1f".format(movie.voteAverage),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = movie.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = movie.releaseDate ?: "Date inconnue",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp
            )
        }
    }
}
