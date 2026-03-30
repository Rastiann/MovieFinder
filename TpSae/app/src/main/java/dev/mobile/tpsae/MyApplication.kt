package dev.mobile.tpsae

import android.app.Application
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlin.getValue
import dev.mobile.tpsae.data.api.MyRepository

class MyApplication : Application() {
    private val httpClient by lazy {
        HttpClient(Android) {
            install(ContentNegotiation) {  // pas HttpClientConfig.install
                json(Json {
                    prettyPrint = true        // pas JsonBuilder.prettyPrint
                    ignoreUnknownKeys = true  // pas JsonBuilder.ignoreUnknownKeys
                })
            }
        }
    }

    val repository by lazy {
        MyRepository(httpClient)
    }
}
