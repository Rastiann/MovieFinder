package dev.mobile.tpsae.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Palette ──────────────────────────────────────────────────────────────────
private val BgDeep      = Color(0xFF0D1117)
private val BgCard      = Color(0xFF161B22)
private val AccentGreen = Color(0xFF00C030)
private val AccentRed   = Color(0xFFE53935)
private val TextPrimary = Color(0xFFF0F6FC)
private val TextMuted   = Color(0xFF8B949E)
private val Border      = Color(0xFF30363D)
private val StarYellow  = Color(0xFFFFC107)

// ── Données fictives (en attendant l'API) ────────────────────────────────────
data class CrewMember(val name: String, val role: String, val avatarColor: Color)
data class CastMember(val name: String, val character: String, val avatarColor: Color)

private val fakeDirectors = listOf(
    CrewMember("Denis Villeneuve", "Réalisateur",    Color(0xFF2A4A6B)),
    CrewMember("Greig Fraser",     "Dir. Photo",     Color(0xFF4A2A6B)),
)
private val fakeCast = listOf(
    CastMember("Timothée Chalamet", "Paul Atreides",  Color(0xFF2A5C3A)),
    CastMember("Zendaya",           "Chani",           Color(0xFF5C3A2A)),
    CastMember("Rebecca Ferguson",  "Lady Jessica",    Color(0xFF2A3A5C)),
    CastMember("Josh Brolin",       "Gurney Halleck",  Color(0xFF5C2A2A)),
    CastMember("Austin Butler",     "Feyd-Rautha",     Color(0xFF4A2A5C)),
)

@Composable
fun MovieScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // ── Hero : affiche pleine largeur ────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .background(Color(0xFF1A2A4A))  // remplacer par backdrop coil
            ) {
                // Icône placeholder
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.Center)
                )

                // Gradient overlay bas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, BgDeep)
                            )
                        )
                )

                // Bouton retour
                Box(
                    modifier = Modifier
                        .padding(top = 52.dp, start = 20.dp)
                        .align(Alignment.TopStart)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0x99000000))
                        .clickable { /* finish() */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // ── Contenu principal ────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-40).dp)
            ) {
                // Affiche miniature + titre côte à côte
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Affiche (poster thumbnail) — remplacer par AsyncImage
                    Box(
                        modifier = Modifier
                            .width(90.dp)
                            .height(135.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2A4A6B))
                            .border(2.dp, AccentGreen, RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .size(32.dp)
                                .align(Alignment.Center)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dune: Part Two",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            lineHeight = 26.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        // Année + note
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("2024", color = TextMuted, fontSize = 13.sp)
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(Border, CircleShape)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = StarYellow,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text("8.2", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("/10", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        // Genres chips
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Sci-Fi", "Aventure").forEach { g ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(BgCard)
                                        .border(1.dp, Border, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(g, color = TextMuted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ── Slogan ───────────────────────────────────────────────────
                Text(
                    text = "« Long live the fighters. »",
                    fontSize = 15.sp,
                    fontStyle = FontStyle.Italic,
                    color = AccentGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))
                HorizontalDivider(color = Border)
                Spacer(Modifier.height(20.dp))

                // ── Synopsis ─────────────────────────────────────────────────
                SectionTitle("Synopsis")
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Paul Atreides s'unit à Chani et aux Fremen pour mener la guerre sainte contre les conspirateurs qui ont détruit sa famille. Confronté au choix entre l'amour de sa vie et le destin de l'univers connu, il s'efforce d'éviter un avenir apocalyptique qu'il est seul à pouvoir prévoir.",
                    color = TextMuted,
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )

                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Border)
                Spacer(Modifier.height(20.dp))

                // ── Réalisateurs / Crew ──────────────────────────────────────
                SectionTitle("Équipe principale")
                Spacer(Modifier.height(12.dp))
                fakeDirectors.forEach { crew ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(crew.avatarColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    crew.name.first().toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(crew.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        Text(crew.role, color = TextMuted, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Border)
                Spacer(Modifier.height(20.dp))

                // ── Casting ──────────────────────────────────────────────────
                SectionTitle("Têtes d'affiche")
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 0.dp)
                ) {
                    items(fakeCast) { cast ->
                        CastCard(cast)
                    }
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .background(AccentGreen, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text.uppercase(),
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun CastCard(cast: CastMember) {
    Column(
        modifier = Modifier
            .width(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(BgCard)
            .border(1.dp, Border, RoundedCornerShape(8.dp))
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar placeholder — remplacer par AsyncImage coil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(cast.avatarColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                cast.name.first().toString(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            cast.name,
            color = TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Text(
            cast.character,
            color = TextMuted,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}
