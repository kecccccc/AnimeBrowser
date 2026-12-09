package com.example.animebrowser

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target

class AnimeAdapter(
    private val animeList: List<Anime>,
    private val onAnimeClick: (Anime) -> Unit,
    private val isTopRated: Boolean = false
) : RecyclerView.Adapter<AnimeAdapter.AnimeViewHolder>() {

    class AnimeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivAnimeImage: ImageView = view.findViewById(R.id.ivAnimeImage)
        val tvAnimeTitle: TextView = view.findViewById(R.id.tvAnimeTitle)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimeViewHolder {
        val layoutId = if (isTopRated) {
            R.layout.item_anime_top_rated
        } else {
            R.layout.item_anime_trending
        }

        val view = LayoutInflater.from(parent.context)
            .inflate(layoutId, parent, false)
        return AnimeViewHolder(view)
    }

    override fun onBindViewHolder(holder: AnimeViewHolder, position: Int) {
        val anime = animeList[position]

        holder.tvAnimeTitle.text = anime.title
        holder.tvRating.text = anime.rating.toString()

        if (!anime.imageUrl.isNullOrEmpty()) {
            com.bumptech.glide.Glide.with(holder.itemView.context)
                .load(anime.imageUrl)
                .centerCrop()
                .placeholder(android.R.color.darker_gray)
                .listener(object : RequestListener<android.graphics.drawable.Drawable> {
                    override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<android.graphics.drawable.Drawable>, isFirstResource: Boolean): Boolean {
                        Log.e("AnimeBrowserDebug", "glide failed isTopRated=$isTopRated url=$model", e)
                        return false
                    }

                    override fun onResourceReady(resource: android.graphics.drawable.Drawable, model: Any, target: Target<android.graphics.drawable.Drawable>?, dataSource: DataSource, isFirstResource: Boolean): Boolean {
                        Log.d("AnimeBrowserDebug", "glide ok isTopRated=$isTopRated url=$model")
                        return false
                    }
                })
                .into(holder.ivAnimeImage)
        } else {
            holder.ivAnimeImage.setBackgroundColor(
                android.graphics.Color.parseColor("#2A2A2A")
            )
        }

        holder.itemView.setOnClickListener {
            onAnimeClick(anime)
        }
    }

    override fun getItemCount(): Int = animeList.size
}