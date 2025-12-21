package com.fajri.lostandfoundapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.fajri.lostandfoundapp.database.laporan.LaporanDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.io.File

class DashboardActivity : AppCompatActivity() {

    private lateinit var db: LaporanDatabase
    private lateinit var tvJumlahLaporan: TextView
    private lateinit var tvJumlahBarangDitemukan: TextView
    private lateinit var mapView: MapView
    private lateinit var myLocationOverlay: MyLocationNewOverlay
    private lateinit var tvWarning: TextView
    private val laporanPoints = mutableListOf<GeoPoint>()
    private val RADIUS_WASPADA = 300.0 // meter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)
        tvWarning = findViewById(R.id.tvWarning)


        // OSMDroid config
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = packageName
        val osmdroidBasePath = File(cacheDir, "osmdroid")
        osmdroidBasePath.mkdirs()
        Configuration.getInstance().osmdroidBasePath = osmdroidBasePath

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)

        // tampil nama user
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseDatabase.getInstance()
                .getReference("users")
                .child(uid)
                .child("username")
                .get()
                .addOnSuccessListener { snapshot ->
                    val username = snapshot.getValue(String::class.java) ?: "Pengguna"
                    tvWelcome.text = "Selamat Datang $username"
                }
                .addOnFailureListener {
                    tvWelcome.text = "Selamat Datang Pengguna"
                }
        }

        // tombol
        findViewById<LinearLayout>(R.id.btnLaporkan).setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnLostFound).setOnClickListener {
            startActivity(Intent(this, BarangHilangActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnProfil).setOnClickListener {
            startActivity(Intent(this, ProfilActivity::class.java))
        }

        // statistik
        tvJumlahLaporan = findViewById(R.id.tvJumlahLaporan)
        tvJumlahBarangDitemukan = findViewById(R.id.tvJumlahBarangDitemukan)

        val laporanRef = FirebaseDatabase.getInstance().getReference("laporan")
        laporanRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var total = 0
                var ditemukan = 0

                for (data in snapshot.children) {
                    total++
                    val jenis = data.child("jenisKejadian").getValue(String::class.java)
                    if (jenis == "Menemukan") {
                        ditemukan++
                    }
                }

                tvJumlahLaporan.text = total.toString()
                tvJumlahBarangDitemukan.text = ditemukan.toString()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@DashboardActivity, "Gagal memuat statistik", Toast.LENGTH_SHORT).show()
            }
        })

        initializeMap()
        requestLocationPermission()
    }

    private fun initializeMap() {

        mapView = findViewById(R.id.mapView)
        mapView.setTileSource(TileSourceFactory.MAPNIK)

        val defaultLocation = GeoPoint(-0.8979832575893926, 100.34958605068229)
        mapView.controller.setZoom(12.0)
        mapView.controller.setCenter(defaultLocation)

        mapView.setMultiTouchControls(true)
        mapView.minZoomLevel = 5.0
        mapView.maxZoomLevel = 19.0

        val provider = GpsMyLocationProvider(this)
        myLocationOverlay = MyLocationNewOverlay(provider, mapView)
        mapView.overlays.add(myLocationOverlay)
        myLocationOverlay.enableMyLocation()

        myLocationOverlay.runOnFirstFix {
            runOnUiThread {
                cekAreaWaspada()
            }
        }


        myLocationOverlay.runOnFirstFix {
            runOnUiThread {
                val userLocation = myLocationOverlay.myLocation
                if (userLocation != null) {
                    mapView.controller.animateTo(userLocation)
                    mapView.controller.setZoom(16.0)
                }
            }
        }

        // 🔥 ini kuncinya — tambahkan marker dari Firebase
        loadRealtimeLaporanMarker()
    }

    private fun loadRealtimeLaporanMarker() {

        val ref = FirebaseDatabase.getInstance().getReference("laporan")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                mapView.overlays.clear()
                mapView.overlays.add(myLocationOverlay)
                laporanPoints.clear()

                for (data in snapshot.children) {

                    val lat = data.child("latitude").getValue(Double::class.java)
                    val lon = data.child("longitude").getValue(Double::class.java)
                    val nama = data.child("namaBarang").getValue(String::class.java)
                    val jenis = data.child("jenisKejadian").getValue(String::class.java)

                    if (lat != null && lon != null) {

                        val point = GeoPoint(lat, lon)
                        laporanPoints.add(point)

                        val marker = Marker(mapView)
                        marker.position = point
                        marker.title = nama
                        marker.subDescription = jenis

                        marker.icon = if (jenis == "Kehilangan") {
                            ContextCompat.getDrawable(
                                this@DashboardActivity,
                                android.R.drawable.presence_busy
                            )
                        } else {
                            ContextCompat.getDrawable(
                                this@DashboardActivity,
                                android.R.drawable.presence_online
                            )
                        }

                        mapView.overlays.add(marker)
                    }
                }

                cekAreaWaspada()
                mapView.invalidate()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun cekAreaWaspada() {

        val userLocation = myLocationOverlay.myLocation ?: return
        var waspada = false

        for (laporan in laporanPoints) {
            val jarak = userLocation.distanceToAsDouble(laporan)
            if (jarak <= RADIUS_WASPADA) {
                waspada = true
                break
            }
        }

        if (waspada) {
            tvWarning.text = "⚠️ Anda berada di area WASPADA"
            tvWarning.setBackgroundColor(
                android.graphics.Color.parseColor("#DC2626") // merah cerah
            )
        } else {
            tvWarning.text = "Anda berada di area Aman"
            tvWarning.setBackgroundColor(
                android.graphics.Color.parseColor("#059669") // hijau cerah
            )
        }
    }



    private fun requestLocationPermission() {
        val granted = PackageManager.PERMISSION_GRANTED

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != granted) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
        } else {
            if (::myLocationOverlay.isInitialized) {
                myLocationOverlay.enableMyLocation()
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (::myLocationOverlay.isInitialized) {
                myLocationOverlay.enableMyLocation()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::mapView.isInitialized) mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (::mapView.isInitialized) mapView.onPause()
    }
}
