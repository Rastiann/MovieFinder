package dev.mobile.tpsae.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CrewMember(
    val name: String,
    val job: String,
    @SerialName("profile_path") val profilePath: String?
)