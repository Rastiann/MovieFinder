package dev.mobile.tpsae.data

import androidx.compose.ui.graphics.Color
import io.ktor.http.Url

data class CastMember(
    val name: String,
    val character: String,
    val avatarColor: Color,
    val image : Url
)