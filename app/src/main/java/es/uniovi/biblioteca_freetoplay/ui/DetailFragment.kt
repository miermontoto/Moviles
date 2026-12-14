package es.uniovi.biblioteca_freetoplay.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.snackbar.Snackbar
import es.uniovi.biblioteca_freetoplay.FreeToPlayApplication
import es.uniovi.biblioteca_freetoplay.R
import es.uniovi.biblioteca_freetoplay.databinding.FragmentDetailBinding
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.CustomViewModelFactory
import es.uniovi.biblioteca_freetoplay.ui.viewmodels.DetailViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Pantalla de detalles de un juego. 
 * Pinta la info que le llega del ViewModel y abre la web del juego si se lo pides.
 */
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels {
        val appContainer = (requireActivity().application as FreeToPlayApplication).container
        CustomViewModelFactory(appContainer.gameRepository)
    }

    private lateinit var screenshotAdapter: ScreenshotAdapter
    private var currentGameUrl: String? = null
    private var currentGameTitle: String? = null
    private var currentGameGenre: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        screenshotAdapter = ScreenshotAdapter()
        binding.rvScreenshots.adapter = screenshotAdapter

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.detail_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return if (menuItem.itemId == R.id.action_share) {
                    shareGame()
                    true
                } else false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        binding.webView.webViewClient = object : android.webkit.WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: android.webkit.WebView?,
                request: android.webkit.WebResourceRequest?
            ): Boolean = false
        }

        binding.webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            javaScriptCanOpenWindowsAutomatically = true
        }

        android.webkit.CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(binding.webView, true)
        }

        binding.webView.setOnTouchListener { v, _ ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }
        
        binding.fabShare.setOnClickListener {
            shareGame()
        }

        binding.btnSaveDiary.setOnClickListener {
            val rating = binding.ratingBar.rating
            val notes = binding.etNotes.text.toString()
            viewModel.saveDiaryEntry(rating, notes)
            android.widget.Toast.makeText(requireContext(), "Diario guardado", android.widget.Toast.LENGTH_SHORT).show()
        }
        
        val gameId = arguments?.getInt("gameId") ?: return
        viewModel.loadGame(gameId)

        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.gameDetail.collectLatest { game ->
                    if (game == null) return@collectLatest

                    binding.tvTitle.text = game.title
                    binding.tvDescription.text = game.description
                    
                    binding.tvDeveloper.text = getString(R.string.detail_developer) + ": " + game.developer
                    binding.tvPublisher.text = getString(R.string.detail_publisher) + ": " + game.publisher
                    binding.tvReleaseDate.text = getString(R.string.detail_release_date) + ": " + game.releaseDate

                    val reqs = game.requirements
                    if (reqs != null) {
                        val osP = getString(R.string.os_prefix)
                        val procP = getString(R.string.processor_prefix)
                        val memP = getString(R.string.memory_prefix)
                        val graphP = getString(R.string.graphics_prefix)
                        val storP = getString(R.string.storage_prefix)
                        
                        binding.tvRequirements.text = "$osP${reqs.os}\n$procP${reqs.processor}\n$memP${reqs.memory}\n$graphP${reqs.graphics}\n$storP${reqs.storage}"
                        binding.tvRequirements.visibility = View.VISIBLE
                        binding.tvRequirementsTitle.visibility = View.VISIBLE
                    } else {
                        binding.tvRequirements.visibility = View.GONE
                        binding.tvRequirementsTitle.visibility = View.GONE
                    }

                    val screenshots = game.screenshots
                    if (!screenshots.isNullOrEmpty()) {
                        binding.tvScreenshotsTitle.visibility = View.VISIBLE
                        binding.rvScreenshots.visibility = View.VISIBLE
                        screenshotAdapter.submitList(screenshots)
                    } else {
                        binding.tvScreenshotsTitle.visibility = View.GONE
                        binding.rvScreenshots.visibility = View.GONE
                    }

                    Glide.with(this@DetailFragment)
                        .load(game.thumbnail)
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .into(binding.ivCover)

                    currentGameUrl = game.gameUrl
                    currentGameTitle = game.title
                    currentGameGenre = game.genre

                    // Solo actualizar los campos del diario si no están siendo editados
                    if (!binding.etNotes.hasFocus()) {
                        binding.ratingBar.rating = game.userRating
                        binding.etNotes.setText(game.userNotes)
                    }

                    if (binding.webView.url == null || binding.webView.url != game.gameUrl) {
                        binding.webView.loadUrl(game.gameUrl)
                    }

                    if (game.isWishlisted) {
                        binding.fabWishlist.setImageResource(R.drawable.ic_star_filled)
                        binding.fabWishlist.setColorFilter(android.graphics.Color.parseColor("#FFD700"))
                    } else {
                        binding.fabWishlist.setImageResource(R.drawable.ic_star_border)
                        binding.fabWishlist.setColorFilter(android.graphics.Color.parseColor("#FFFFFF"))
                    }

                    binding.fabWishlist.setOnClickListener {
                        binding.fabWishlist.animate()
                            .rotationBy(360f)
                            .scaleX(1.2f).scaleY(1.2f)
                            .setDuration(200)
                            .withEndAction {
                                binding.fabWishlist.animate()
                                    .scaleX(1f).scaleY(1f)
                                    .setDuration(150)
                                    .start()
                            }
                            .start()
                            
                        viewModel.toggleWishlist(game)
                        val message = if (!game.isWishlisted) "Añadido a favoritos" else "Eliminado de favoritos"
                        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun shareGame() {
        val url = currentGameUrl ?: return
        val title = currentGameTitle ?: "Free-to-Play Game"
        val genre = currentGameGenre ?: "Juego"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "¡Mira este juego gratuito! Se llama $title y es un $genre. Descárgalo aquí: $url")
        }
        startActivity(Intent.createChooser(shareIntent, "Compartir juego"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
