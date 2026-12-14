package es.uniovi.biblioteca_freetoplay.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.uniovi.biblioteca_freetoplay.data.repository.GameRepository
import es.uniovi.biblioteca_freetoplay.domain.models.Game
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** ViewModel de la lista de deseados (Wishlist). Pilla los favoritos directamente de la base de datos. */
class WishlistViewModel(repository: GameRepository) : ViewModel() {

    val wishlistedGames: StateFlow<List<Game>> = repository.getWishlist()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
