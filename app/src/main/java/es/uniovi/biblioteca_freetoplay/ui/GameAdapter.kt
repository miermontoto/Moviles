package es.uniovi.biblioteca_freetoplay.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import es.uniovi.biblioteca_freetoplay.databinding.ItemGameBinding
import es.uniovi.biblioteca_freetoplay.domain.models.Game

/** Adaptador del catálogo. Pinta las tarjetas de juegos y anima el tamaño al pulsarlas. */
class GameAdapter(
    private val onClick: (Game) -> Unit
) : ListAdapter<Game, GameAdapter.GameViewHolder>(GameDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val binding = ItemGameBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GameViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class GameViewHolder(
        private val binding: ItemGameBinding,
        private val onClick: (Game) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(game: Game) {
            binding.tvTitle.text = game.title
            binding.chipGenre.text = game.genre
            binding.tvPlatform.text = game.platform

            Glide.with(binding.root.context)
                .load(game.thumbnail)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(binding.ivThumbnail)

            binding.root.setOnTouchListener { view, event ->
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(150).start()
                    }
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        view.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                    }
                }
                false
            }

            binding.root.setOnClickListener {
                onClick(game)
            }
        }
    }

    class GameDiffCallback : DiffUtil.ItemCallback<Game>() {
        override fun areItemsTheSame(oldItem: Game, newItem: Game): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Game, newItem: Game): Boolean {
            return oldItem == newItem
        }
    }
}
