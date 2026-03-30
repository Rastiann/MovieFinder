package dev.mobile.tpsae.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CastMember (
    val name : String,
    val character : String,
    @SerialName("profile_path") val profilePath : String
)