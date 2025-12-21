package com.ghifarie.cookingmama

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.FragmentHomeBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Adapter
    private lateinit var recipeAdapter: RecipeAdapter
    private lateinit var historyAdapter: SearchHistoryAdapter

    // Data List
    private val recipeList = ArrayList<Recipe>()
    private val historyList = ArrayList<String>()

    // Shared Preferences untuk Simpan Riwayat
    private lateinit var sharedPreferences: SharedPreferences
    private val PREF_NAME = "SearchHistoryPref"
    private val KEY_HISTORY = "history_items"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ============================================================
        // 1. AMBIL NAMA DARI FIREBASE AUTH
        // ============================================================
        val user = FirebaseAuth.getInstance().currentUser

        // Ambil displayName. Jika null (belum diset), pakai "Koki"
        val username = user?.displayName ?: "Koki"

        // Set ke TextView
        binding.tvHeaderTitle.text = "Halo, $username!"

        // ============================================================
        // 2. SETUP DATA LAINNYA
        // ============================================================

        // Init Shared Preferences (Hanya untuk Riwayat Search)
        sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

        setupRecipeRecyclerView()
        setupHistoryRecyclerView()

        // 3. Muat data awal
        loadHistory() // Muat riwayat tersimpan
        fetchRecipesFromApi("Chicken") // Load resep populer default

        // 4. LOGIKA FOKUS SEARCH BAR (Tampilkan/Sembunyikan Riwayat)
        binding.etSearch.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                showHistoryMode(true)
            } else {
                showHistoryMode(false)
            }
        }

        // 5. LOGIKA SEARCH (ENTER DI KEYBOARD)
        binding.etSearch.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val query = textView.text.toString().trim()
                performSearch(query)
                true
            } else {
                false
            }
        }

        // 6. LOGIKA SEARCH ICON (DI LAYOUT)
        binding.inputLayoutSearch.setEndIconOnClickListener {
            val query = binding.etSearch.text.toString().trim()
            performSearch(query)
        }

        // 7. LIHAT SEMUA KATEGORI
        binding.tvCategorySeeAll.setOnClickListener {
            val intent = Intent(context, CategoryActivity::class.java)
            startActivity(intent)
        }
    }

    // --- SETUP RECYCLER VIEW ---

    private fun setupRecipeRecyclerView() {
        recipeAdapter = RecipeAdapter(recipeList)
        binding.rvPopularRecipes.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = recipeAdapter
            isNestedScrollingEnabled = false // Agar scroll lancar di dalam ScrollView
        }
    }

    private fun setupHistoryRecyclerView() {
        historyAdapter = SearchHistoryAdapter(
            historyList,
            onItemClick = { query ->
                // Jika user klik teks riwayat -> Isi search bar & Cari
                binding.etSearch.setText(query)
                performSearch(query)
            },
            onDeleteClick = { query ->
                // Jika user klik silang -> Hapus item ini
                removeFromHistory(query)
            }
        )
        binding.rvSearchHistory.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = historyAdapter
        }
    }

    // --- LOGIKA UTAMA SEARCH ---

    private fun performSearch(query: String) {
        if (query.isNotEmpty()) {
            saveToHistory(query) // 1. Simpan ke riwayat

            // 2. Bersihkan fokus dan sembunyikan keyboard
            binding.etSearch.clearFocus()
            hideKeyboard()

            // 3. Pindah ke Activity Hasil Pencarian
            val intent = Intent(context, SearchResultActivity::class.java)
            intent.putExtra("EXTRA_QUERY", query)
            startActivity(intent)
        } else {
            Toast.makeText(context, "Ketik nama makanan dulu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showHistoryMode(showHistory: Boolean) {
        if (showHistory) {
            binding.layoutHomeContent.visibility = View.GONE
            binding.layoutSearchHistory.visibility = View.VISIBLE
        } else {
            binding.layoutHomeContent.visibility = View.VISIBLE
            binding.layoutSearchHistory.visibility = View.GONE
        }
    }

    // --- MANAJEMEN RIWAYAT (SHARED PREFERENCES) ---

    private fun loadHistory() {
        val historyString = sharedPreferences.getString(KEY_HISTORY, "") ?: ""
        if (historyString.isNotEmpty()) {
            historyList.clear()
            historyList.addAll(historyString.split(","))
            historyAdapter.notifyDataSetChanged()
        }
    }

    private fun saveToHistory(query: String) {
        // Cek duplikat, jika ada hapus yang lama biar yang baru di atas
        if (historyList.contains(query)) {
            historyList.remove(query)
        }

        historyList.add(0, query) // Tambah di paling atas

        // Batasi maksimal 5 riwayat (opsional)
        if (historyList.size > 5) {
            historyList.removeAt(historyList.size - 1)
        }

        saveListToPrefs()
        historyAdapter.notifyDataSetChanged()
    }

    private fun removeFromHistory(query: String) {
        historyList.remove(query)
        saveListToPrefs()
        historyAdapter.notifyDataSetChanged()
    }

    private fun saveListToPrefs() {
        val joinedString = historyList.joinToString(",")
        sharedPreferences.edit().putString(KEY_HISTORY, joinedString).apply()
    }

    // --- API CALL (Hanya untuk Resep Populer di Home) ---

    private fun fetchRecipesFromApi(query: String) {
        binding.progressBar.visibility = View.VISIBLE
        // Pastikan konten home terlihat saat loading awal
        binding.layoutHomeContent.visibility = View.VISIBLE

        ApiConfig.getApiService().searchRecipes(query).enqueue(object : Callback<RecipeResponse> {
            override fun onResponse(call: Call<RecipeResponse>, response: Response<RecipeResponse>) {
                if (!isAdded) return
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful) {
                    val meals = response.body()?.meals
                    recipeList.clear()
                    if (meals != null) {
                        recipeList.addAll(meals)
                    }
                    recipeAdapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<RecipeResponse>, t: Throwable) {
                if (!isAdded) return
                binding.progressBar.visibility = View.GONE
                Toast.makeText(context, "Gagal memuat resep populer", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun hideKeyboard() {
        val imm = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}