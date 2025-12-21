package com.ghifarie.cookingmama

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.FragmentResepKuBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ResepKuFragment : Fragment() {

    private var _binding: FragmentResepKuBinding? = null
    private val binding get() = _binding!!
    private lateinit var recipeList: ArrayList<UserRecipe>
    private lateinit var adapter: UserRecipeAdapter
    private lateinit var dbRef: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResepKuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. CEK LOGIN: Apakah user sudah login?
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            // Jika belum login, lempar ke LoginActivity
            val intent = Intent(activity, LoginActivity::class.java) // Ganti LoginActivity sesuai nama file loginmu
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            return
        }

        // Setup RecyclerView
        binding.rvMyRecipes.layoutManager = LinearLayoutManager(context)
        recipeList = ArrayList()
        adapter = UserRecipeAdapter(recipeList) { selectedRecipe ->
            val intent = Intent(context, DetailUserRecipeActivity::class.java)
            intent.putExtra("EXTRA_DATA", selectedRecipe)
            startActivity(intent)
        }
        binding.rvMyRecipes.adapter = adapter

        // Tombol Tambah Resep
        binding.fabAddRecipe.setOnClickListener {
            startActivity(Intent(context, AddEditRecipeActivity::class.java))
        }

        // 2. Ambil Data (Tampilkan Loading jika perlu)
        fetchMyRecipes(currentUser.uid)
    }

    private fun fetchMyRecipes(userId: String) {
        // Tampilkan loading (jika kamu punya ProgressBar di layout, misal binding.progressBar.visibility = View.VISIBLE)

        dbRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("my_recipes")

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                recipeList.clear()
                if (snapshot.exists()) {
                    for (recipeSnap in snapshot.children) {
                        val recipe = recipeSnap.getValue(UserRecipe::class.java)
                        if (recipe != null) {
                            recipeList.add(recipe)
                        }
                    }
                    // Data ditemukan
                } else {
                    // Data kosong, bisa tampilkan Toast atau Text "Belum ada resep"
                }
                adapter.notifyDataSetChanged()

                // Sembunyikan loading (binding.progressBar.visibility = View.GONE)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Gagal mengambil data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}