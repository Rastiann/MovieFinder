package dev.mobile.tpsae.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductionCompany(
    val name: String,
    @SerialName("logo_path") val logoPath: String?,
)