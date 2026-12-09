package com.example.animebrowser

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavouritesFragment : Fragment() {

    private lateinit var rvFavouritesList: RecyclerView
    private lateinit var emptyStateContainer: LinearLayout
    private lateinit var tvEmptyMessage: TextView
    private lateinit var tvEmptySubMessage: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_favourites, container, false)

        rvFavouritesList = view.findViewById(R.id.rvFavouritesList)
        emptyStateContainer = view.findViewById(R.id.emptyStateContainer)
        tvEmptyMessage = view.findViewById(R.id.tvEmptyMessage)
        tvEmptySubMessage = view.findViewById(R.id.tvEmptySubMessage)

        loadFavourites()

        return view
    }
    //Ponovo poziva loadfavourites kada se korisnik vrati sa detail stranice
    override fun onResume() {
        super.onResume()
        loadFavourites()
    }
    //proverava da li je korisnik logovan putem usersession, sakriva listu ukoliko nije i izbacuje poruku
    // ako je ulogovan i ima favoorite , poziva .getanimelist  da dobije objekte , i prikazuje ih
    private fun loadFavourites() {
        if (!UserSession.isLoggedIn(requireContext())) {
            rvFavouritesList.visibility = View.GONE
            emptyStateContainer.visibility = View.VISIBLE
            tvEmptyMessage.text = "Login to see your favourites"
            tvEmptySubMessage.text = "Create an account or login to save your favourite anime"
            return
        }
        val favouriteIds = FavoritesManager.getFavorites(requireContext())

        if (favouriteIds.isEmpty()) {

            rvFavouritesList.visibility = View.GONE
            emptyStateContainer.visibility = View.VISIBLE
            tvEmptyMessage.text = "No favourites yet"
            tvEmptySubMessage.text = "Add anime to your favourites to see them here"
            return
        }


        val favouriteAnime = AnimeDataStore.getAnimeList(requireContext(), favouriteIds)

        if (favouriteAnime.isEmpty()) {

            rvFavouritesList.visibility = View.GONE
            emptyStateContainer.visibility = View.VISIBLE
            tvEmptyMessage.text = "No favourites yet"
            tvEmptySubMessage.text = "Add anime to your favourites to see them here"
            return
        }


        emptyStateContainer.visibility = View.GONE
        rvFavouritesList.visibility = View.VISIBLE

        rvFavouritesList.layoutManager = LinearLayoutManager(requireContext())
        rvFavouritesList.adapter = TrendingListAdapter(favouriteAnime) { anime ->
            openAnimeDetail(anime)
        }
    }

    private fun openAnimeDetail(anime: Anime) {
        val intent = Intent(requireContext(), AnimeDetailActivity::class.java).apply {
            putExtra("ANIME_ID", anime.id)
            putExtra("ANIME_TITLE", anime.title)
            putExtra("ANIME_RATING", anime.rating)
        }
        startActivity(intent)
    }
}
