package es.uniovi.biblioteca_freetoplay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.uniovi.biblioteca_freetoplay.data.repository.GameRepository
import es.uniovi.biblioteca_freetoplay.domain.models.Game
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

/** Posibles estados visuales del catálogo. */
sealed class CatalogUiState {
    object Loading : CatalogUiState()
    data class Success(val games: List<Game>) : CatalogUiState()
    data class Error(val message: String) : CatalogUiState()
}

/** 
 * ViewModel del catálogo. Filtra los juegos por texto (vía BD) y por plataforma (en memoria).
 * Sobrevive a la rotación de pantalla gracias al StateFlow.
 */
class CatalogViewModel(private val repository: GameRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedPlatformFilter = MutableStateFlow("")
    private val _selectedGenreFilter = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CatalogUiState> = _searchQuery
        .flatMapLatest { query ->
            repository.getGames(query)
        }
        .combine(_selectedPlatformFilter) { games, platformFilter -> Pair(games, platformFilter) }
        .combine(_selectedGenreFilter) { (games, platformFilter), genreFilter ->
            var filteredGames = games

            if (platformFilter.isNotEmpty()) {
                filteredGames = filteredGames.filter { it.platform.contains(platformFilter, ignoreCase = true) }
            }

            if (genreFilter.isNotEmpty()) {
                filteredGames = filteredGames.filter { it.genre.contains(genreFilter, ignoreCase = true) }
            }

            CatalogUiState.Success(filteredGames) as CatalogUiState
        }
        .catch { e ->
            emit(CatalogUiState.Error(e.message ?: "Error desconocido"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CatalogUiState.Loading
        )

    fun searchGames(query: String) {
        _searchQuery.value = query
    }

    fun setPlatformFilter(platform: String) {
        _selectedPlatformFilter.value = platform
    }

    fun setGenreFilter(genre: String) {
        _selectedGenreFilter.value = genre
    }
}
