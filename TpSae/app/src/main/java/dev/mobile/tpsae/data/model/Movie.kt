package dev.mobile.tpsae.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieItem(
    val title: String,
    @SerialName("release_date") val releaseDate: String,
    @SerialName("poster_path") val posterPath: String,
    @SerialName("vote_average") val voteAverage: Float,
)

object MoviesData {
    val movies = mutableListOf(
        MovieItem(
            title = "Dune: Part Two",
            releaseDate = "2024-03-01",
            posterPath = "/cdqLnri3NEGcmfnqwk2TOGSTvVs.jpg",
            voteAverage = 8.2f
        ),
        MovieItem(
            title = "Oppenheimer",
            releaseDate = "2023-07-19",
            posterPath = "/8Gxv8giaFQWtGPBRzBBuFGAfLHU.jpg",
            voteAverage = 8.5f
        ),
        MovieItem(
            title = "Past Lives",
            releaseDate = "2023-06-02",
            posterPath = "/k3waqVXSnQCHFnLFRGFqVzCCpAn.jpg",
            voteAverage = 7.9f
        ),
        MovieItem(
            title = "Poor Things",
            releaseDate = "2023-12-08",
            posterPath = "/kCGlIMHnOm8JPXNbike8miQcgLN.jpg",
            voteAverage = 8.0f
        ),
        MovieItem(
            title = "The Zone of Interest",
            releaseDate = "2023-12-15",
            posterPath = "/hUu9zyZmKuTFMhykDFOopnSPLLX.jpg",
            voteAverage = 7.4f
        ),
        MovieItem(
            title = "Anatomy of a Fall",
            releaseDate = "2023-08-23",
            posterPath = "/up1DstGe8KOfCFbyrYMDaHCQJhj.jpg",
            voteAverage = 7.7f
        ),
        MovieItem(
            title = "Killers of the Flower Moon",
            releaseDate = "2023-10-20",
            posterPath = "/dB6aHCMBcFpjVAyAMrxqiGboTER.jpg",
            voteAverage = 7.6f
        ),
        MovieItem(
            title = "Alien: Romulus",
            releaseDate = "2024-08-14",
            posterPath = "/b33nnKl1GSFbao4l3fZDDqsMx0F.jpg",
            voteAverage = 7.2f
        ),
        MovieItem(
            title = "Inside Out 2",
            releaseDate = "2024-06-14",
            posterPath = "/vpnVM9B6NMmQpWeZvzLvDESb2QY.jpg",
            voteAverage = 7.8f
        ),
        MovieItem(
            title = "Furiosa",
            releaseDate = "2024-05-24",
            posterPath = "/iADOJ8Zymht2JPMoy3R7xceZprc.jpg",
            voteAverage = 7.3f
        )
    )
}