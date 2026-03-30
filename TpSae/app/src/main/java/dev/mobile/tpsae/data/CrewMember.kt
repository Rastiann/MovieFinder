package dev.mobile.tpsae.data

import androidx.compose.ui.graphics.Color
import io.ktor.http.Url

data class CrewMember(
    val name: String,
    val role: String,
    val avatarColor: Color,
    val image : Url
)
