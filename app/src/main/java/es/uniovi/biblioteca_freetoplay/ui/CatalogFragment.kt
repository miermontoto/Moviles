package es.uniovi.biblioteca_freetoplay.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.widget.SearchView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import es.uniovi.biblioteca_freetoplay.FreeToPlayApplication
import es.uniovi.biblioteca_freetoplay.R
import es.uniovi.biblioteca_freetoplay.databinding.FragmentCatalogBinding
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.CatalogUiState
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.CatalogViewModel
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.CustomViewModelFactory
import kotlinx.coroutines.launch

/**
 * Pantalla del catálogo. Solo pinta lo que le manda el ViewModel, no tiene lógica propia.
 * Pone 1 columna en móviles y 3 en tabletas.
 */
class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CatalogViewModel by viewModels {
        val appContainer = (requireActivity().application as FreeToPlayApplication).container
        CustomViewModelFactory(appContainer.gameRepository)
    }

    private lateinit var gameAdapter: GameAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchView()
        setupChipGroup()
        setupGenreSpinner()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val columns = resources.getInteger(R.integer.grid_columns)
        
        gameAdapter = GameAdapter { game ->
            val bundle = bundleOf("gameId" to game.id)
            findNavController().navigate(R.id.action_catalogFragment_to_detailFragment, bundle)
        }
        
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), columns)
            adapter = gameAdapter
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.searchGames(query ?: "")
                binding.searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.searchGames(newText ?: "")
                return true
            }
        })
    }

    private fun setupChipGroup() {
        binding.chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<Chip>(checkedIds.first())
                val filterValue = if (chip.id == R.id.chipFilterAll) "" else chip.text.toString()
                viewModel.setPlatformFilter(filterValue)
            } else {
                binding.chipFilterAll.isChecked = true
            }
        }
    }

    private fun setupGenreSpinner() {
        val genres = resources.getStringArray(R.array.genre_filter_options)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, genres)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerGenre.adapter = adapter

        // Valores reales exactos tal y como los devuelve la API en inglés.
        val apiGenreValues = arrayOf(
            "", // 0: Todos
            "Shooter", // 1
            "RPG", // 2
            "MMORPG", // 3
            "Battle Royale", // 4
            "Strategy", // 5
            "Action RPG", // 6
            "Fighting", // 7
            "MOBA", // 8
            "Card Game", // 9
            "Social", // 10
            "Sports", // 11
            "Racing", // 12
            "Fantasy" // 13
        )

        binding.spinnerGenre.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Pasamos el valor en inglés de la API correspondiente al índice, 
                // en lugar de la cadena traducida de la UI.
                val filterValue = if (position in apiGenreValues.indices) apiGenreValues[position] else ""
                viewModel.setGenreFilter(filterValue)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is CatalogUiState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.recyclerView.visibility = View.GONE
                            binding.tvEmptyState.visibility = View.GONE
                        }
                        is CatalogUiState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            if (state.games.isEmpty()) {
                                binding.recyclerView.visibility = View.GONE
                                binding.tvEmptyState.visibility = View.VISIBLE
                            } else {
                                binding.recyclerView.visibility = View.VISIBLE
                                binding.tvEmptyState.visibility = View.GONE
                                gameAdapter.submitList(state.games)
                            }
                        }
                        is CatalogUiState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.tvEmptyState.apply {
                                text = getString(R.string.error_prefix, state.message)
                                visibility = View.VISIBLE
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
