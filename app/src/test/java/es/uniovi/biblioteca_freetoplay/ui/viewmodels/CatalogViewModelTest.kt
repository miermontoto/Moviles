package es.uniovi.biblioteca_freetoplay.ui.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import es.uniovi.biblioteca_freetoplay.data.repository.GameRepository
import es.uniovi.biblioteca_freetoplay.domain.models.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: GameRepository
    private lateinit var viewModel: CatalogViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(GameRepository::class.java)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when platform filter is applied, state emits filtered games`() = runTest(testDispatcher) {
        val game1 = Game(1, "Game 1", "image1", "Short", "MMORPG", "PC", "Dev", "Pub", "2020", "url", "Desc", emptyList(), null, false, 0f, "")
        val game2 = Game(2, "Game 2", "image2", "Short", "Strategy", "Web Browser", "Dev", "Pub", "2021", "url", "Desc", emptyList(), null, false, 0f, "")
        val mockGames = listOf(game1, game2)

        `when`(repository.getGames("")).thenReturn(flowOf(mockGames))

        viewModel = CatalogViewModel(repository)

        // Aplicamos un filtro
        viewModel.setPlatformFilter("Web")

        // Para recolectar un StateFlow (SharingStarted.WhileSubscribed), necesitamos un recolector
        val collectJob = backgroundScope.launch {
            viewModel.uiState.collect {}
        }

        testScheduler.advanceUntilIdle()

        val currentState = viewModel.uiState.value
        assertTrue(currentState is CatalogUiState.Success)
        val successState = currentState as CatalogUiState.Success

        // Debe haber solo 1 juego filtrado
        assertEquals(1, successState.games.size)
        assertEquals("Web Browser", successState.games[0].platform)
        
        collectJob.cancel()
    }
}
