package com.malifood.app.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.malifood.app.core.error.toCatalogErrorMessageRes
import com.malifood.app.data.model.Dish
import com.malifood.app.data.model.Restaurant
import com.malifood.app.data.repository.AppCatalogRepository
import com.malifood.app.data.repository.CatalogRepository
import com.malifood.app.data.repository.FavoritesRepository
import com.malifood.app.data.repository.InMemoryFavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.util.Locale

data class SearchResultItem(
    val dish: Dish,
    val restaurantName: String
)

sealed interface SearchUiState {
    data object Loading : SearchUiState

    data class Content(
        val query: String,
        val suggestions: List<String>,
        val results: List<SearchResultItem>,
        val showSuggestions: Boolean
    ) : SearchUiState

    data class Empty(
        val query: String
    ) : SearchUiState

    data class Error(
        val message: String? = null,
        val messageRes: Int? = null
    ) : SearchUiState
}

class SearchViewModel(
    private val catalogRepository: CatalogRepository = AppCatalogRepository,
    private val favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
) : ViewModel() {

    private var allRestaurants: List<Restaurant> = emptyList()
    private var allItems: List<SearchResultItem> = emptyList()
    private var currentQuery: String = ""
    private var showSuggestions: Boolean = false
    private var catalogLoaded: Boolean = false

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Loading)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val favoriteDishIds: StateFlow<Set<String>> = favoritesRepository.favoriteDishIds

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        _uiState.value = SearchUiState.Loading
        viewModelScope.launch {
            try {
                allRestaurants = catalogRepository.getRestaurants()
                val restaurantsById = allRestaurants.associateBy { it.id }
                allItems = catalogRepository.getDishes().map { dish ->
                    SearchResultItem(
                        dish = dish,
                        restaurantName = restaurantsById[dish.restaurantId]?.name.orEmpty()
                    )
                }
                catalogLoaded = true
                emitSearchState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                catalogLoaded = false
                _uiState.value = SearchUiState.Error(messageRes = e.toCatalogErrorMessageRes())
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        currentQuery = newQuery
        showSuggestions = newQuery.isNotBlank()
        if (catalogLoaded) {
            emitSearchState()
        }
    }

    fun onSuggestionSelected(suggestion: String) {
        currentQuery = suggestion
        showSuggestions = false
        if (catalogLoaded) {
            emitSearchState()
        }
    }

    fun clearQuery() {
        currentQuery = ""
        showSuggestions = false
        if (catalogLoaded) {
            emitSearchState()
        }
    }

    fun toggleFavorite(dishId: String) {
        favoritesRepository.toggle(dishId)
    }

    private fun emitSearchState() {
        val normalizedQuery = normalizeForSearch(currentQuery)
        if (normalizedQuery.isEmpty()) {
            _uiState.value = SearchUiState.Content(
                query = currentQuery,
                suggestions = emptyList(),
                results = emptyList(),
                showSuggestions = false
            )
            return
        }

        val matchingResults = allItems.filter { item ->
            normalizeForSearch(item.dish.name).contains(normalizedQuery) ||
                normalizeForSearch(item.restaurantName).contains(normalizedQuery)
        }

        val suggestions = buildSuggestions(normalizedQuery)

        _uiState.value = if (matchingResults.isEmpty()) {
            SearchUiState.Empty(query = currentQuery)
        } else {
            SearchUiState.Content(
                query = currentQuery,
                suggestions = suggestions,
                results = matchingResults,
                showSuggestions = showSuggestions && suggestions.isNotEmpty()
            )
        }
    }

    private fun buildSuggestions(normalizedQuery: String): List<String> {
        val candidates = buildList {
            allItems.forEach { add(it.dish.name) }
            allRestaurants.forEach { add(it.name) }
        }
        return candidates
            .distinct()
            .filter { normalizeForSearch(it).contains(normalizedQuery) }
            .take(MAX_SUGGESTIONS)
    }

    companion object {
        private const val MAX_SUGGESTIONS = 6
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

        internal fun normalizeForSearch(text: String): String {
            val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
            return decomposed
                .replace(DIACRITICS_REGEX, "")
                .lowercase(Locale.ROOT)
                .trim()
        }

        fun factory(
            catalogRepository: CatalogRepository = AppCatalogRepository,
            favoritesRepository: FavoritesRepository = InMemoryFavoritesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel(catalogRepository, favoritesRepository) as T
            }
        }
    }
}
