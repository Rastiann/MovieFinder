package dev.mobile.sae_application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.mobile.sae_application.ui.theme.SAE_ApplicationTheme

// ── Palette Letterboxd-like ──────────────────────────────────────────────────
private val BgDeep      = Color(0xFF0D1117)
private val BgCard      = Color(0xFF161B22)
private val BgInput     = Color(0xFF1C2333)
private val AccentGreen = Color(0xFF00C030)   // vert Letterboxd
private val AccentRed   = Color(0xFFE53935)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted   = Color(0xFF8B949E)
private val Border      = Color(0xFF30363D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SearchScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen() {
    var title    by remember { mutableStateOf("") }
    var studio   by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var actor    by remember { mutableStateOf("") }
    var year     by remember { mutableStateOf("") }
    var genre    by remember { mutableStateOf("") }
    var genreExpanded by remember { mutableStateOf(false) }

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
                onValueChange = { title = it },
                label = "Titre du film",
                icon = Icons.Default.Search
            )

            CineField(
                value = studio,
                onValueChange = { studio = it },
                label = "Studio / Producteur",
                icon = Icons.Default.Home  // était Business
            )

            CineField(
                value = director,
                onValueChange = { director = it },
                label = "Réalisateur",
                icon = Icons.Default.PlayArrow  // était Videocam
            )

            CineField(
                value = actor,
                onValueChange = { actor = it },
                label = "Acteur / Actrice",
                icon = Icons.Default.Person  // déjà ok
            )

            CineField(
                value = year,
                onValueChange = { year = it },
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
                        .clickable { genreExpanded = !genreExpanded }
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
                                genre = it
                                genreExpanded = true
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
                            .border(1.dp, Border, RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                    ) {
                        filteredGenres.take(6).forEach { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        genre = g
                                        genreExpanded = false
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
                onClick = { /* lancer ResultsActivity */ },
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
                    title = ""; studio = ""; director = ""; actor = ""; year = ""; genre = ""
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Réinitialiser les filtres", color = TextMuted, fontSize = 12.sp)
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
@Preview(showBackground = true)
@Composable
fun MyColumnContent() {
    SAE_ApplicationTheme {
        MyColumnContent()
    }
}