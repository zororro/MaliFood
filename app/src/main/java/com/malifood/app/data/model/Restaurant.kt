package com.malifood.app.data.model

data class Restaurant(
    val id: String,
    val name: String,
    val city: String,
    val neighborhood: String? = null
)
