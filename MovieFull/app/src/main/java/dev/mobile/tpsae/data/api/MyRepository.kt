package dev.mobile.tpsae.data.api

import android.os.Build
import dev.mobile.tpsae.data.model.CastMember
import dev.mobile.tpsae.data.model.CrewMember
import dev.mobile.tpsae.data.model.Genre
import dev.mobile.tpsae.data.model.MovieDetails
import dev.mobile.tpsae.data.model.MovieFullDetails
import dev.mobile.tpsae.data.model.MovieItem
import dev.mobile.tpsae.data.model.Search
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.Serializable
import java.util.Locale


// Toutes les réponses direct de l'API (elles sont ici sinon le dossier data serait trop gros)
@Serializable
data class PersonSearchResponse(val results: List<PersonResult>)

@Serializable
data class PersonResult(val id: Int)

@Serializable
data class CompanySearchResponse(val results: List<CompanyResult>)

@Serializable
data class CompanyResult(val id: Int)

@Serializable
data class CreditResponse(
    val crew: List<CrewMember>,
    val cast: List<CastMember>
)

@Serializable
data class MovieResponse(
    val results: List<MovieItem>,
)

@Serializable
data class GenreResponse(
    val genres: List<Genre>,
)

class MyRepository(private val client: HttpClient) {

    private val apiKey: String = "472069dc92079fbf32fbe2e44f7ad8bf"

    private val language: String
        get() {
            val locale = Locale.getDefault()
            val supported = listOf("fr-FR", "en-US")
            return if (locale.toLanguageTag() in supported) locale.toLanguageTag() else "en-US"
        }

    suspend fun getMovies(search: Search): Resource<MovieResponse> {
        return try {
            val actorId = if (search.actor.isNotBlank()) getPersonId(search.actor) else null
            val directorId =
                if (search.director.isNotBlank()) getPersonId(search.director) else null
            val studioId = if (search.studio.isNotBlank()) getCompanyId(search.studio) else null

            val url = if (search.title.isNotBlank()) {
                "https://api.themoviedb.org/3/search/movie"
            } else {
                "https://api.themoviedb.org/3/discover/movie"
            }

            val response = client.get(url) {
                parameter("api_key", apiKey)
                parameter("language", language)
                parameter("page", 1)


                if (search.title.isNotBlank()) {
                    parameter("query", search.title)
                    if (search.year > 0) parameter("primary_release_year", search.year)
                } else {
                    parameter("sort_by", "popularity.desc")
                    if (search.year > 0) parameter("primary_release_year", search.year)
                    search.genreId?.let { parameter("with_genres", it) }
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
                        val matchGenre =
                            search.genreId == null || movie.genreIds.contains(search.genreId)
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


    private suspend fun getPersonId(name: String): Int? {
        return try {
            val response = client.get("https://api.themoviedb.org/3/search/person") {
                parameter("api_key", apiKey)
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
                parameter("api_key", apiKey)
                parameter("query", name)
            }
            if (response.status.value in 200..299) {
                response.body<CompanySearchResponse>().results.firstOrNull()?.id
            } else null
        } catch (e: Exception) {
            null
        }
    }


    suspend fun getMovieFullInfo(movieId: Int): Resource<MovieFullDetails> {
        return try {

            val detailsRessource = getMovieDetails(movieId)
            val creditsResource = getMovieCredits(movieId)

            if (creditsResource is Resource.Success && detailsRessource is Resource.Success) {
                Resource.Success(MovieFullDetails(detailsRessource.data, creditsResource.data))
            } else if (creditsResource is Resource.Error) {
                Resource.Error(creditsResource.exception)
            } else if (detailsRessource is Resource.Error) {
                Resource.Error(detailsRessource.exception)
            } else {
                Resource.Error(Exception("Erreur inconnue"))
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
                parameter("api_key", apiKey)
                parameter("language", language)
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

    suspend fun getMovieDetails(movieId: Int): Resource<MovieDetails> {
        return try {
            val response = client.get(
                "https://api.themoviedb.org/3/movie/${movieId}"
            ) {
                parameter("api_key", apiKey)
                parameter("language", language)
            }
            if (response.status.value in 200..299) {
                Resource.Success(response.body<MovieDetails>())
            } else {
                Resource.Error(Exception("Erreur HTTP crédits: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    suspend fun getGenres(): Resource<GenreResponse> {
        return try {
            val response = client.get(
                "https://api.themoviedb.org/3/genre/movie/list"
            ) {
                parameter("api_key", apiKey)
                parameter("language", language)
            }
            if (response.status.value in 200..299) {
                Resource.Success(response.body<GenreResponse>())
            } else {
                Resource.Error(Exception("Erreur HTTP crédits: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }
}
