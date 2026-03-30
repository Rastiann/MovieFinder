package dev.mobile.tpsae.ui.search

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mobile.tpsae.activity.ListMoviesActivity

// ── Palette Letterboxd-like ──────────────────────────────────────────────────
private val BgDeep = Color(0xFF0D1117)
private val BgCard = Color(0xFF161B22)
private val BgInput = Color(0xFF1C2333)
private val AccentGreen = Color(0xFF00C030)
private val AccentRed = Color(0xFFE53935)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted = Color(0xFF8B949E)
private val Border = Color(0xFF30363D)


@Composable
fun SearchScreen(
    modifier: Modifier,
    searchViewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory)
) {

    val context = LocalContext.current

    val title by searchViewModel.title.collectAsStateWithLifecycle()
    val studio by searchViewModel.studio.collectAsStateWithLifecycle()
    val director by searchViewModel.director.collectAsStateWithLifecycle()
    val actor by searchViewModel.actor.collectAsStateWithLifecycle()
    val year by searchViewModel.year.collectAsStateWithLifecycle()
    val genre by searchViewModel.genre.collectAsStateWithLifecycle()
    val genreExpanded by searchViewModel.genreExpanded.collectAsStateWithLifecycle()

    val uiState by searchViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is SearchState.SuccessMovies) {
            val intent = Intent(context, ListMoviesActivity::class.java)
            context.startActivity(intent)
        }
    }

    if (uiState is SearchState.Error) {
        val message = (uiState as SearchState.Error).message

        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                TextButton(onClick = {
                    searchViewModel.clearError()
                }) {
                    Text("OK")
                }
            },
            title = {
                Text("Erreur")
            },
            text = {
                Text(message)
            }
        )
    }

    val allGenres = listOf(
        "Action", "Adventure", "Animation", "Comedy", "Crime",
        "Documentary", "Drama", "Fantasy", "Horror", "Music",
        "Mystery", "Romance", "Science Fiction", "Thriller", "Western"
    )
    val filteredGenres = remember(genre) {
        if (genre.isBlank()) allGenres
        else allGenres.filter { it.contains(genre, ignoreCase = true) }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Header ──────────────────────────────────────────────────────
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "CINÉSCOPE",
                    fontSize = 11.sp,
                    letterSpacing = 6.sp,
                    color = AccentGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Recherche",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    lineHeight = 34.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Trouvez le film parfait",
                    fontSize = 13.sp,
                    color = TextMuted,
                    fontStyle = FontStyle.Italic
                )
            }

            // ── Titre ────────────────────────────────────────────────────────
            CineField(
                value = title,
                onValueChange = { searchViewModel.title.value = it },
                label = "Titre du film",
                icon = Icons.Default.Search
            )

            CineField(
                value = studio,
                onValueChange = { searchViewModel.studio.value = it },
                label = "Studio / Producteur",
                icon = Icons.Default.Home  // était Business
            )

            CineField(
                value = director,
                onValueChange = { searchViewModel.director.value = it },
                label = "Réalisateur",
                icon = Icons.Default.PlayArrow  // était Videocam
            )

            CineField(
                value = actor,
                onValueChange = { searchViewModel.actor.value = it },
                label = "Acteur / Actrice",
                icon = Icons.Default.Person  // déjà ok
            )

            CineField(
                value = year.toString(),
                onValueChange = {
                    searchViewModel.year.value = it.toIntOrNull() ?: searchViewModel.year.value
                },
                label = "Année de sortie  (ex: 2023)",
                icon = Icons.Default.DateRange  // était CalendarToday
            )

            // ── Genre avec dropdown filtrant ─────────────────────────────────
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgInput)
                        .border(
                            width = 1.dp,
                            color = if (genreExpanded) AccentGreen else Border,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { searchViewModel.genreExpanded.value = !genreExpanded }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = null,
                            tint = if (genreExpanded) AccentGreen else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        OutlinedTextField(
                            value = genre,
                            onValueChange = {
                                searchViewModel.genre.value = it
                                searchViewModel.genreExpanded.value = true
                            },
                            placeholder = {
                                Text("Genre", color = TextMuted, fontSize = 14.sp)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = AccentGreen
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Icon(
                            imageVector = if (genreExpanded) Icons.Default.KeyboardArrowUp
                            else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = genreExpanded && filteredGenres.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                            .background(BgCard)
                            .border(
                                1.dp,
                                Border,
                                RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
                            )
                    ) {
                        filteredGenres.take(6).forEach { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchViewModel.genre.value = g
                                        searchViewModel.genreExpanded.value = false
                                    }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(AccentGreen, RoundedCornerShape(50))
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(g, color = TextPrimary, fontSize = 14.sp)
                            }
                            if (g != filteredGenres.take(6).last()) {
                                HorizontalDivider(color = Border, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // ── Bouton Rechercher ────────────────────────────────────────────
            Button(
                onClick = {
                    searchViewModel.getSearch()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text(
                    "RECHERCHER",
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    fontSize = 13.sp
                )
            }

            // ── Reset ────────────────────────────────────────────────────────
            TextButton(
                onClick = {
                    searchViewModel.reset()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Réinitialiser les filtres", color = TextMuted, fontSize = 12.sp)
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

@Composable
private fun CineField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(label, color = TextMuted, fontSize = 14.sp) },
        leadingIcon = {
            Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = BgInput,
            unfocusedContainerColor = BgInput,
            focusedBorderColor = AccentGreen,
            unfocusedBorderColor = Border,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = AccentGreen
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
