package dev.mobile.tpsae.data

import io.ktor.http.Url

data class Movie(
    val id: Int,
    val title : String,
    val year : Int,
    val rating : Float,
    val image : Url
)
