package dev.mobile.tpsae.data.model

import kotlinx.serialization.SerialName

data class MovieDetails(
    @SerialName("backdrop_path") val backdropPath: String,
    @SerialName("poster_path") val posterPath: String,
    val genres: List<Genre>,
    val title: String,
    @SerialName("release_date") val releaseDate: String,
    @SerialName("vote_average") val voteAverage: Float,
    val tagline: String,
    val overview : String,
    @SerialName("production_companies") val productionCompanies : List<ProductionCompany>,
)