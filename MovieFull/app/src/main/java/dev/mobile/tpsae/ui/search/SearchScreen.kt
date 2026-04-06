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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.mobile.tpsae.R
import dev.mobile.tpsae.activity.ListMoviesActivity
import dev.mobile.tpsae.data.model.Search
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

// ── Palette Letterboxd-like ──────────────────────────────────────────────────
private val BgDeep = Color(0xFF0D1117)
private val BgCard = Color(0xFF161B22)
private val BgInput = Color(0xFF1C2333)
private val AccentGreen = Color(0xFF00C030)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted = Color(0xFF8B949E)
private val Border = Color(0xFF30363D)


@Composable
fun SearchScreen(
    modifier: Modifier,
    searchViewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory)
) {

    val context = LocalContext.current
    val search by searchViewModel.search.collectAsStateWithLifecycle()
    val genreExpanded by searchViewModel.genreExpanded.collectAsStateWithLifecycle()
    val genres by searchViewModel.genres.collectAsStateWithLifecycle()


    val filteredGenres = remember(search.genre, genres) {
        if (search.genre.isBlank()) genres
        else genres.filter { it.name.contains(search.genre, ignoreCase = true) }
    }


    LaunchedEffect(null) {
        searchViewModel.getGenres()
    }

    LaunchedEffect(search.genre) {
        val genre = genres.find { it.name == search.genre }

        if (genre !== null) {
            searchViewModel.search.value = search.copy(genreId = genre.id)
        } else {
            searchViewModel.search.value.genreId = null
        }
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
                    text = stringResource(R.string.app_name).uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 6.sp,
                    color = AccentGreen,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.search_title_activity),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    lineHeight = 34.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.search_description_activity),
                    fontSize = 13.sp,
                    color = TextMuted,
                    fontStyle = FontStyle.Italic
                )
            }

            // ── Titre ────────────────────────────────────────────────────────
            CineField(
                value = search.title,
                onValueChange = { searchViewModel.search.value = search.copy(title = it) },
                label = stringResource(R.string.search_title),
                icon = Icons.Default.Search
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
                        .clickable {
                            searchViewModel.genreExpanded.value = !genreExpanded
                        }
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
                            value = search.genre,
                            onValueChange = {
                                searchViewModel.search.value = search.copy(genre = it)
                                searchViewModel.genreExpanded.value = true
                            },
                            placeholder = {
                                Text(
                                    stringResource(R.string.search_genre),
                                    color = TextMuted,
                                    fontSize = 14.sp
                                )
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
                        filteredGenres.take(5).forEach { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        searchViewModel.search.value = search.copy(genre = g.name)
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
                                Text(g.name, color = TextPrimary, fontSize = 14.sp)
                            }
                            if (g != filteredGenres.take(6).last()) {
                                HorizontalDivider(color = Border, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }

            CineField(
                value = search.studio,
                onValueChange = { searchViewModel.search.value = search.copy(studio = it) },
                label = stringResource(R.string.search_studio),
                icon = Icons.Default.Home
            )

            CineField(
                value = search.director,
                onValueChange = { searchViewModel.search.value = search.copy(director = it) },
                label = stringResource(R.string.search_director),
                icon = Icons.Default.PlayArrow
            )

            CineField(
                value = search.actor,
                onValueChange = { searchViewModel.search.value = search.copy(actor = it) },
                label = stringResource(R.string.search_actor),
                icon = Icons.Default.Person
            )

            CineField(
                value = search.year.toString(),
                onValueChange = {
                    searchViewModel.search.value =
                        search.copy(year = it.toIntOrNull() ?: search.year)
                },
                label = "Année de sortie  (ex: 2023)",
                icon = Icons.Default.DateRange
            )

            //slider maxResults
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.search_maxRes)} : ${search.maxResults}",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${(search.maxResults+19)/20} page(s)",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
                Slider(
                    value = search.maxResults.toFloat(),
                    onValueChange = {
                        searchViewModel.search.value = search.copy(maxResults = it.roundToInt())
                    },
                    valueRange = 20f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = AccentGreen,
                        activeTrackColor = AccentGreen,
                        inactiveTrackColor = Border
                    )
                )
            }

            //search
            Button(
                onClick = {
                    val intent: Intent = Intent(context, ListMoviesActivity::class.java)
                    intent.putExtra(ListMoviesActivity.EXTRA_SEARCH, Json.encodeToString(search))
                    context.startActivity(intent)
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
                    stringResource(R.string.search_button),
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    fontSize = 13.sp
                )
            }

            //reset
            TextButton(
                onClick = {
                    searchViewModel.reset()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.search_reset), color = TextMuted, fontSize = 12.sp)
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
