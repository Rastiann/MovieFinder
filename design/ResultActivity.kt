package dev.mobile.sae_application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Palette ──────────────────────────────────────────────────────────────────
private val BgDeep      = Color(0xFF0D1117)
private val BgCard      = Color(0xFF161B22)
private val AccentGreen = Color(0xFF00C030)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted   = Color(0xFF8B949E)
private val Border      = Color(0xFF30363D)
private val StarYellow  = Color(0xFFFFC107)

// ── Données fictives pour prévisualiser le design ────────────────────────────
data class MovieItem(
    val id: Int,
    val title: String,
    val year: String,
    val rating: Float,
    val posterPlaceholder: Color  // remplacé par coil plus tard
)

private val fakeMovies = listOf(
    MovieItem(1,  "Dune: Part Two",          "2024", 8.2f, Color(0xFF2A4A6B)),
    MovieItem(2,  "Oppenheimer",             "2023", 8.5f, Color(0xFF5C3A1E)),
    MovieItem(3,  "Past Lives",              "2023", 7.9f, Color(0xFF1E3A5C)),
    MovieItem(4,  "Poor Things",             "2023", 8.0f, Color(0xFF4A1E5C)),
    MovieItem(5,  "The Zone of Interest",    "2023", 7.4f, Color(0xFF1E4A2A)),
    MovieItem(6,  "Anatomy of a Fall",       "2023", 7.7f, Color(0xFF5C4A1E)),
    MovieItem(7,  "Killers of the Flower Moon","2023",7.6f,Color(0xFF5C1E1E)),
    MovieItem(8,  "Alien: Romulus",          "2024", 7.2f, Color(0xFF1A3A1A)),
    MovieItem(9,  "Inside Out 2",            "2024", 7.8f, Color(0xFF1E4A5C)),
    MovieItem(10, "Furiosa",                 "2024", 7.3f, Color(0xFF5C3A1E)),
)

class ResultsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ResultsScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen() {
    var sortExpanded by remember { mutableStateOf(false) }
    var sortLabel    by remember { mutableStateOf("Popularité") }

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
                            .clickable { /* finish() */ }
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
                            "${fakeMovies.size} films trouvés",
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
                                Icons.Default.Sort,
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
            items(fakeMovies) { movie ->
                MovieCard(movie = movie, onClick = { /* startActivity DetailActivity */ })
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
                .background(movie.posterPlaceholder)
        ) {
            // Overlay gradient bas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.35f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC000000))
                        )
                    )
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
                    "%.1f".format(movie.rating),
                    color = TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Icône play (placeholder image)
            Icon(
                Icons.Default.Movie,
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
                text = movie.year,
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
