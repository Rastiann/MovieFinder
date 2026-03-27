package dev.mobile.tp4debut.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import io.ktor.http.parameters
import kotlinx.serialization.json.Json

class MyRepository (private val client: HttpClient) {

    suspend fun get(): Resource<String> {
        return try {
            val response = client.get("https://www.perdu.com")
            if (response.status.value in 200..299) {
                Resource.Success(response.bodyAsText())
            } else {
                Resource.Error(Exception("Erreur HTTP: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

    suspend fun post(): Resource<String> {

        return try {
            val response = client.submitForm(
                url = "https://httpbin.org/post",
                formParameters = parameters {
                    append("Bastian", "COCHARD")
                    append("password", "1234")
                }
            )

            if (response.status.value in 200..299) {
                Resource.Success(response.bodyAsText())
            } else {
                Resource.Error(Exception("Erreur HTTP : ${response.status.value}"))
            }

        } catch (e: Exception) {
            Resource.Error(e)
        }

    }

    suspend fun getImage(): Resource<String> {
        return Resource.Success("https://picsum.photos/200/300")
    }

    suspend fun getJson(id: Int): Resource<Todo> {
        return try {
            val response = client.get("https://jsonplaceholder.typicode.com/todos/${id}")
            if (response.status.value in 200..299) {
                Resource.Success(Json.decodeFromString<Todo>(response.bodyAsText()))
            } else {
                Resource.Error(Exception("Erreur HTTP: ${response.status.value}"))
            }
        } catch (e: Exception) {
            Resource.Error(e)
        }
    }

}