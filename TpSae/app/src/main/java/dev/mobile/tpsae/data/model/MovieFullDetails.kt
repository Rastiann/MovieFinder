package dev.mobile.tpsae.data.model

import dev.mobile.tpsae.data.model.response.CreditResponse
import kotlinx.serialization.Serializable

@Serializable
data class MovieFullDetails(
    val details: MovieDetails,
    val credits: CreditResponse
)
