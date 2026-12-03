package com.example.beasiswakuapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.beasiswakuapp.databinding.ActivityDetailBeasiswaBinding

class DetailBeasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBeasiswaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBeasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val nama = intent.getStringExtra("NAMA") ?: "-"
        val penyelenggara = intent.getStringExtra("PENYELENGGARA") ?: "-"
        val kategori = intent.getStringExtra("KATEGORI") ?: "-"
        val deadline = intent.getStringExtra("DEADLINE") ?: "-"
        val deskripsi = intent.getStringExtra("DESKRIPSI") ?: "-"
        val link = intent.getStringExtra("LINK") ?: ""

        binding.tvDetailNama.text = nama
        binding.tvDetailPenyelenggara.text = "Penyelenggara: $penyelenggara"
        binding.tvDetailKategori.text = kategori
        binding.tvDetailDeadline.text = "Batas Pendaftaran: $deadline"
        binding.tvDetailDeskripsi.text = deskripsi.ifEmpty { "Tidak ada keterangan tambahan." }

        binding.btnBukaWeb.setOnClickListener {
            if (link.isEmpty()) {
                Toast.makeText(this, "Link pendaftaran belum tersedia", Toast.LENGTH_SHORT).show()
            } else {
                val url = if (link.startsWith("http://") || link.startsWith("https://")) link else "https://$link"
                val intent = Intent(this, WebViewActivity::class.java).apply {
                    putExtra("URL", url)
                }
                startActivity(intent)
            }
        }
    }
}