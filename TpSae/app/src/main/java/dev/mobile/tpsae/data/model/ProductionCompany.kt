package dev.mobile.tpsae.data.model

import kotlinx.serialization.SerialName

data class ProductionCompany(
    val name: String,
    @SerialName("logo_path") val logoPath: String,
)