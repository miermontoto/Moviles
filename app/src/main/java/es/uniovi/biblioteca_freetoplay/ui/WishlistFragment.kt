package es.uniovi.biblioteca_freetoplay.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import es.uniovi.biblioteca_freetoplay.FreeToPlayApplication
import es.uniovi.biblioteca_freetoplay.R
import es.uniovi.biblioteca_freetoplay.databinding.FragmentWishlistBinding
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.CustomViewModelFactory
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.WishlistViewModel
import kotlinx.coroutines.launch

/**
 * Pantalla de favoritos (Wishlist).
 * Reutiliza las mismas tarjetas del catálogo pero solo enseña los juegos guardados.
 */
class WishlistFragment : Fragment() {

    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WishlistViewModel by viewModels {
        val appContainer = (requireActivity().application as FreeToPlayApplication).container
        CustomViewModelFactory(appContainer.gameRepository)
    }

    private lateinit var gameAdapter: GameAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val columns = resources.getInteger(R.integer.grid_columns)
        
        gameAdapter = GameAdapter { game ->
            val bundle = bundleOf("gameId" to game.id)
            findNavController().navigate(R.id.action_wishlistFragment_to_detailFragment, bundle)
        }
        
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), columns)
            adapter = gameAdapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.wishlistedGames.collect { games ->
                    if (games.isEmpty()) {
                        binding.recyclerView.visibility = View.GONE
                        binding.tvEmptyState.visibility = View.VISIBLE
                    } else {
                        binding.recyclerView.visibility = View.VISIBLE
                        binding.tvEmptyState.visibility = View.GONE
                        gameAdapter.submitList(games)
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
