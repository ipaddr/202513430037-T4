package com.fajri.lostandfoundapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class LaporanActivity : AppCompatActivity() {

    companion object {
        private const val CAMERA_REQUEST_CODE = 100
        private const val GALLERY_REQUEST_CODE = 101
    }

    private var currentPhotoPath: String? = null

    // ===== GPS =====
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private var currentLat: Double? = null
    private var currentLon: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan)

        // ==== REQUEST CAMERA PERMISSION BIAR GA FORCE CLOSE ====
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                999
            )
        }

        val edtNamaBarang = findViewById<EditText>(R.id.edtNamaBarang)
        val spinnerJenis = findViewById<Spinner>(R.id.spinnerJenis)
        val edtDeskripsi = findViewById<EditText>(R.id.edtDeskripsi)
        val btnKirim = findViewById<Button>(R.id.btnKirim)
        val uploadFoto = findViewById<LinearLayout>(R.id.uploadFoto)
        val edtLokasi = findViewById<EditText>(R.id.edtLokasi)
        val imgFoto = findViewById<ImageView>(R.id.imgFoto)

        // ===== INISIASI GPS =====
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        getUserLocation()

        // Spinner opsi
        val jenisList = listOf("Kehilangan", "Menemukan")
        spinnerJenis.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jenisList)

        uploadFoto.setOnClickListener {
            showPhotoOptions()
        }

        btnKirim.setOnClickListener {

            val namaBarang = edtNamaBarang.text.toString()
            val jenisKejadian = spinnerJenis.selectedItem.toString()
            val deskripsi = edtDeskripsi.text.toString()
            val lokasi = edtLokasi.text.toString()

            if (namaBarang.isEmpty() || deskripsi.isEmpty() || lokasi.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (currentLat == null || currentLon == null) {
                Toast.makeText(this, "GPS belum aktif!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val emailUser = FirebaseAuth.getInstance().currentUser?.email ?: "null"
            val tanggal = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
            val fotoPath = currentPhotoPath
            val laporanId = UUID.randomUUID().toString()

            val laporan = mapOf(
                "id" to laporanId,
                "namaBarang" to namaBarang,
                "jenisKejadian" to jenisKejadian,
                "lokasi" to lokasi,
                "tanggal" to tanggal,
                "deskripsi" to deskripsi,
                "userId" to emailUser,
                "foto" to fotoPath,
                "latitude" to currentLat,
                "longitude" to currentLon
            )

            FirebaseDatabase.getInstance()
                .getReference("laporan")
                .child(laporanId)
                .setValue(laporan)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Laporan berhasil dikirim!",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Gagal kirim laporan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
    }

    private fun getUserLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                222
            )

        } else {

            fusedLocationProviderClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    currentLat = loc.latitude
                    currentLon = loc.longitude
                }
            }
        }
    }

    private fun showPhotoOptions() {
        val options = arrayOf("Ambil Foto", "Pilih dari Galeri", "Batal")
        AlertDialog.Builder(this)
            .setTitle("Pilih Sumber Foto")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openCamera() {

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        val photoFile: File? =
            try {
                createImageFile()
            } catch (e: IOException) {
                e.printStackTrace(); null
            }

        photoFile?.let {
            val photoURI: Uri =
                FileProvider.getUriForFile(this, "${packageName}.fileprovider", it)

            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)

            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            startActivityForResult(intent, CAMERA_REQUEST_CODE)
        }
    }

    private fun openGallery() {
        val intent =
            Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, GALLERY_REQUEST_CODE)
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_${timeStamp}_"

        val storageDir: File? = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val image = File.createTempFile(
            imageFileName,
            ".jpg",
            storageDir
        )

        currentPhotoPath = image.absolutePath
        return image
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        val imgFoto = findViewById<ImageView>(R.id.imgFoto)

        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {

            currentPhotoPath?.let {

                val bitmap = BitmapFactory.decodeFile(it)
                imgFoto.setImageBitmap(bitmap)
            }
        }
    }
}
