package dev.mobile.tpsae.data.api

import dev.mobile.tpsae.data.model.response.MovieResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.parameters

class MyRepository(private val client: HttpClient) {

    private val apiKey: String =
        "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI0NzIwNjlkYzkyMDc5ZmJmMzJmYmUyZTQ0ZjdhZDhiZiIsIm5iZiI6MTc3NDg3NDEyNi43MzMsInN1YiI6IjY5Y2E2ZTBlYWYwNmQ3YmI4M2NlMzcwZiIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.sjQtokVe5R_TAu5NBnXj4pVaeJx9-rJoIUVNJp9-6rM"
    private val apiKey2: String =
        "472069dc92079fbf32fbe2e44f7ad8bf"


    suspend fun getMovies(): Resource<MovieResponse> {
        return try {
            val response = client.get("https://api.themoviedb.org/3/discover/movie") {
                parameter("api_key", apiKey2)
                parameter("page", 1)
            }
            if (response.status.value in 200..299) {
                Resource.Success(response.body<MovieResponse>())
            } else {
                Resource.Error(Exception("Erreur HTTP: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }


    suspend fun getMovieCredit(genres: List<Int>): Resource<MovieResponse> {
        return try {
            val response = client.get("https://api.themoviedb.org/3/discover/movie") {
                parameter("api_key", apiKey)
                parameter("page", 1)
            }
            if (response.status.value in 200..299) {
                Resource.Success(response.body<MovieResponse>())
            } else {
                Resource.Error(kotlin.Exception("Erreur HTTP: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

//    suspend fun post(): Resource<String> {
//
//        return try {
//            val response = client.submitForm(
//                url = "https://httpbin.org/post",
//                formParameters = parameters {
//                    append("Bastian", "COCHARD")
//                    append("password", "1234")
//                }
//            )
//
//            if (response.status.value in 200..299) {
//                Resource.Success(response.bodyAsText())
//            } else {
//                Resource.Error(kotlin.Exception("Erreur HTTP : ${response.status.value}"))
//            }
//
//        } catch (e: Exception) {
//            Resource.Error(e)
//        }
//
//    }
//
//    suspend fun getImage(): Resource<String> {
//        return Resource.Success("https://picsum.photos/200/300")
//    }

//    suspend fun getJson(id: Int): Resource<Todo> {
//        return try {
//            val response = client.get("https://jsonplaceholder.typicode.com/todos/${id}")
//            if (response.status.value in 200..299) {
//                Resource.Success(Json.decodeFromString<Todo>(response.bodyAsText()))
//            } else {
//                Resource.Error(kotlin.Exception("Erreur HTTP: ${response.status.value}"))
//            }
//        } catch (e: Exception) {
//            Resource.Error(e)
//        }
//    }

}