package dev.mobile.tpsae.data.api

import dev.mobile.tpsae.data.model.MovieDetails
import dev.mobile.tpsae.data.model.MovieFullDetails
import dev.mobile.tpsae.data.model.Search
import dev.mobile.tpsae.data.model.response.CreditResponse
import dev.mobile.tpsae.data.model.response.MovieResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.Serializable

@Serializable
data class PersonSearchResponse(val results: List<PersonResult>)

@Serializable
data class PersonResult(val id: Int)

@Serializable
data class CompanySearchResponse(val results: List<CompanyResult>)

@Serializable
data class CompanyResult(val id: Int)

class MyRepository(private val client: HttpClient) {

    private val apiKey2: String = "472069dc92079fbf32fbe2e44f7ad8bf"

    private suspend fun getPersonId(name: String): Int? {
        return try {
            val response = client.get("https://api.themoviedb.org/3/search/person") {
                parameter("api_key", apiKey2)
                parameter("query", name)
            }
            if (response.status.value in 200..299) {
                response.body<PersonSearchResponse>().results.firstOrNull()?.id
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun getCompanyId(name: String): Int? {
        return try {
            val response = client.get("https://api.themoviedb.org/3/search/company") {
                parameter("api_key", apiKey2)
                parameter("query", name)
            }
            if (response.status.value in 200..299) {
                response.body<CompanySearchResponse>().results.firstOrNull()?.id
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getMovies(search: Search): Resource<MovieResponse> {
        return try {
            val actorId = if (search.actor.isNotBlank()) getPersonId(search.actor) else null
            val directorId =
                if (search.director.isNotBlank()) getPersonId(search.director) else null
            val studioId = if (search.studio.isNotBlank()) getCompanyId(search.studio) else null
            val genreId = getGenreId(search.genre)

            val url = if (search.title.isNotBlank()) {
                "https://api.themoviedb.org/3/search/movie"
            } else {
                "https://api.themoviedb.org/3/discover/movie"
            }

            val response = client.get(url) {
                parameter("api_key", apiKey2)
                parameter("language", "fr-FR")
                parameter("page", 1)


                if (search.title.isNotBlank()) {
                    parameter("query", search.title)
                    if (search.year > 0) parameter("primary_release_year", search.year)
                } else {
                    parameter("sort_by", "popularity.desc")
                    if (search.year > 0) parameter("primary_release_year", search.year)
                    genreId?.let { parameter("with_genres", it) }
                    actorId?.let { parameter("with_cast", it) }
                    directorId?.let { parameter("with_crew", it) }
                    studioId?.let { parameter("with_companies", it) }
                }
            }

            if (response.status.value in 200..299) {
                var result = response.body<MovieResponse>()

                // Filtrage manuel si on a utilisé search/movie (car il supporte peu de filtres)
                if (search.title.isNotBlank()) {
                    val filtered = result.results.filter { movie ->
                        val matchGenre = genreId == null || movie.genreIds.contains(genreId)
                        // Note: filtrer par acteur/réalisateur/studio manuellement nécessite des appels par film, 
                        // ce qui est trop lourd. On se limite au genre pour le filtrage manuel post-search.
                        matchGenre
                    }
                    result = result.copy(results = filtered)
                }

                Resource.Success(result)
            } else {
                Resource.Error(Exception("Erreur TMDB: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    private fun getGenreId(name: String): Int? = when (name) {
        "Action" -> 28
        "Adventure" -> 12
        "Animation" -> 16
        "Comedy" -> 35
        "Crime" -> 80
        "Documentary" -> 99
        "Drama" -> 18
        "Fantasy" -> 14
        "Horror" -> 27
        "Music" -> 10402
        "Mystery" -> 9648
        "Romance" -> 10749
        "Science Fiction" -> 878
        "Thriller" -> 53
        "Western" -> 37
        else -> null
    }

    suspend fun getMovieDetails(movieId: Int): Resource<MovieFullDetails> {
        return try {
            val detailResponse = client.get(
                "https://api.themoviedb.org/3/movie/${movieId}"
            ) {
                parameter("api_key", apiKey2)
                parameter("language", "fr-FR")
            }

            if (detailResponse.status.value in 200..299) {
                val details = detailResponse.body<MovieDetails>()
                
                // On récupère aussi les crédits
                val creditResource = getMovieCredits(movieId)
                
                if (creditResource is Resource.Success) {
                    Resource.Success(MovieFullDetails(details, creditResource.data))
                } else if (creditResource is Resource.Error) {
                    Resource.Error(creditResource.exception)
                } else {
                    Resource.Error(Exception("Erreur lors de la récupération des crédits"))
                }
            } else {
                Resource.Error(Exception("Erreur HTTP détails: ${detailResponse.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    suspend fun getMovieCredits(movieId: Int): Resource<CreditResponse> {
        return try {
            val response = client.get(
                "https://api.themoviedb.org/3/movie/${movieId}/credits"
            ) {
                parameter("api_key", apiKey2)
                parameter("language", "fr-FR")
            }
            if (response.status.value in 200..299) {
                Resource.Success(response.body<CreditResponse>())
            } else {
                Resource.Error(Exception("Erreur HTTP crédits: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }
}
