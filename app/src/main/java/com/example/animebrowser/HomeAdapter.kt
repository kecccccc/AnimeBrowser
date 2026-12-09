package com.example.animebrowser

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment : Fragment() {

    private lateinit var rvTrending: RecyclerView
    private lateinit var rvTopRated: RecyclerView
    private lateinit var ivSearch: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        rvTrending = view.findViewById(R.id.rvTrending)
        rvTopRated = view.findViewById(R.id.rvTopRated)
        ivSearch = view.findViewById(R.id.ivSearch)

        // setup recyclerview
        setupTrending()
        setupTopRated()

        // onclick
        ivSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        //refresh kada se vraca sa detailed anime page-a
        setupTrending()
        setupTopRated()
    }

    private fun setupTrending() {
        // fetchuje trenutne sezonske anime sa api-ja
        RetrofitClient.apiService.getCurrentSeasonAnime(page = 1, limit = 10).enqueue(object : retrofit2.Callback<JikanSeasonAnimeResponse> {
            override fun onResponse(call: retrofit2.Call<JikanSeasonAnimeResponse>, response: retrofit2.Response<JikanSeasonAnimeResponse>) {
                Log.d("AnimeBrowserDebug", "trending onResponse code=${response.code()} bodyNull=${response.body() == null}")
                if (response.isSuccessful && response.body() != null) {
                    val animeList = response.body()!!.data.map { it.toAnime() }
                    Log.d("AnimeBrowserDebug", "trending items=${animeList.size}")

                    // cuvanje anime data
                    animeList.forEach { anime ->
                        AnimeDataStore.saveAnime(requireContext(), anime)
                    }

                    rvTrending.layoutManager = LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )

                    rvTrending.adapter = AnimeAdapter(
                        animeList = animeList,
                        onAnimeClick = { anime ->
                            openAnimeDetail(anime)
                        },
                        isTopRated = false
                    )
                } else {
                    Log.e("AnimeBrowserDebug", "trending failed code=${response.code()} errorBody=${response.errorBody()?.string()}")
                    Toast.makeText(requireContext(), "Failed to load trending anime", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: retrofit2.Call<JikanSeasonAnimeResponse>, t: Throwable) {
                Log.e("AnimeBrowserDebug", "trending onFailure", t)
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupTopRated() {
        // fetch top anime od api-ja
        RetrofitClient.apiService.getTopAnime(page = 1, limit = 10).enqueue(object : retrofit2.Callback<JikanTopAnimeResponse> {
            override fun onResponse(call: retrofit2.Call<JikanTopAnimeResponse>, response: retrofit2.Response<JikanTopAnimeResponse>) {
                Log.d("AnimeBrowserDebug", "topRated onResponse code=${response.code()} bodyNull=${response.body() == null}")
                if (response.isSuccessful && response.body() != null) {
                    val animeList = response.body()!!.data.map { it.toAnime() }
                    Log.d("AnimeBrowserDebug", "topRated items=${animeList.size}")

                    // save data
                    animeList.forEach { anime ->
                        AnimeDataStore.saveAnime(requireContext(), anime)
                    }

                    rvTopRated.layoutManager = LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )

                    rvTopRated.adapter = AnimeAdapter(
                        animeList = animeList,
                        onAnimeClick = { anime ->
                            openAnimeDetail(anime)
                        },
                        isTopRated = true
                    )
                } else {
                    Log.e("AnimeBrowserDebug", "topRated failed code=${response.code()} errorBody=${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: retrofit2.Call<JikanTopAnimeResponse>, t: Throwable) {
                Log.e("AnimeBrowserDebug", "topRated onFailure", t)
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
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