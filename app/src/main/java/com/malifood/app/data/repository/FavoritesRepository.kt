package com.malifood.app.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface FavoritesRepository {
    val favoriteDishIds: StateFlow<Set<String>>
    fun add(dishId: String)
    fun remove(dishId: String)
    fun toggle(dishId: String)
    fun clear()
}

/**
 * Instance unique partagée entre tous les écrans.
 * Les favoris sont conservés uniquement en mémoire (perdus à la fermeture de l'application).
 */
object InMemoryFavoritesRepository : FavoritesRepository {
    private val _favoriteDishIds = MutableStateFlow<Set<String>>(emptySet())
    override val favoriteDishIds: StateFlow<Set<String>> = _favoriteDishIds.asStateFlow()

    override fun add(dishId: String) {
        _favoriteDishIds.update { it + dishId }
    }

    override fun remove(dishId: String) {
        _favoriteDishIds.update { it - dishId }
    }

    override fun toggle(dishId: String) {
        _favoriteDishIds.update { current ->
            if (dishId in current) current - dishId else current + dishId
        }
    }

    override fun clear() {
        _favoriteDishIds.value = emptySet()
    }
}
