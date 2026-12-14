package es.uniovi.biblioteca_freetoplay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.uniovi.biblioteca_freetoplay.data.repository.GameRepository
import es.uniovi.biblioteca_freetoplay.domain.models.Game
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** 
 * ViewModel de la pantalla de detalles.
 * Carga los datos base desde Room y baja de internet la información extra (requisitos, capturas).
 */
class DetailViewModel(private val repository: GameRepository) : ViewModel() {

    private val _gameId = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val gameDetail: StateFlow<Game?> = _gameId
        .filterNotNull()
        .flatMapLatest { id -> repository.getGame(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun loadGame(id: Int) {
        _gameId.value = id
        
        viewModelScope.launch {
            repository.syncGameDetails(id)
        }
    }

    fun toggleWishlist(game: Game) {
        viewModelScope.launch {
            repository.setWishlistStatus(game.id, !game.isWishlisted)
        }
    }

    fun saveDiaryEntry(rating: Float, notes: String) {
        val gameId = _gameId.value ?: return
        viewModelScope.launch {
            repository.saveDiaryEntry(gameId, rating, notes)
        }
    }
}
