package com.ghifarie.cookingmama

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ghifarie.cookingmama.databinding.FragmentMarketBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior

class MarketFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMarketBinding? = null
    private val binding get() = _binding!!
    private lateinit var mMap: GoogleMap
    private lateinit var marketAdapter: MarketAdapter
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>

    // DATA MANUAL (Isi sesuai keinginanmu)
    private val listPasar = listOf(
        MarketLocation("Pasar Kotagede", "Jl. Mondorakan, Purbayan, Kotagede", -7.8282, 110.3995),
        MarketLocation("Pasar Telo Karangkajen", "Jl. Sisingamangaraja, Mergangsan", -7.8248, 110.3759),
        MarketLocation("Pasar Giwangan", "Jl. Imogiri Timur, Giwangan", -7.8341, 110.3881)
    )

    private val listSupermarket = listOf(
        MarketLocation("Superindo Banguntapan", "Jl. Gedongkuning No.133", -7.8093, 110.3998),
        MarketLocation("Indogrosir Yogyakarta", "Jl. Magelang KM.6", -7.7554, 110.3630)
    )

    private val listTokoKue = listOf(
        MarketLocation("Toko Bahan Kue Progo", "Jl. Mayor Suryotomo No.31", -7.7972, 110.3713)
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMarketBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)

        // Inisialisasi Adapter
        marketAdapter = MarketAdapter(emptyList()) { loc ->
            val uri = Uri.parse("google.navigation:q=${loc.latitude},${loc.longitude}")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply { setPackage("com.google.android.apps.maps") }
            startActivity(intent)
        }

        binding.rvMarketList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = marketAdapter
        }

        val mapFragment = childFragmentManager.findFragmentById(R.id.google_map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Listener untuk Chips
        binding.chipPasar.setOnClickListener { displayLocations(listPasar) }
        binding.chipSupermarket.setOnClickListener { displayLocations(listSupermarket) }
        binding.chipBahanKue.setOnClickListener { displayLocations(listTokoKue) }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        // Pindahkan kamera awal ke Yogyakarta (atau lokasi user)
        val jogja = LatLng(-7.7956, 110.3695)
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jogja, 12f))

        // Tampilkan pasar secara default saat peta terbuka
        displayLocations(listPasar)
    }

    private fun displayLocations(locations: List<MarketLocation>) {
        mMap.clear()
        for (loc in locations) {
            val pos = LatLng(loc.latitude, loc.longitude)
            mMap.addMarker(MarkerOptions().position(pos).title(loc.name))
        }

        marketAdapter.updateData(locations)

        if (locations.isNotEmpty()) {
            val first = LatLng(locations[0].latitude, locations[0].longitude)
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(first, 14f))
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}