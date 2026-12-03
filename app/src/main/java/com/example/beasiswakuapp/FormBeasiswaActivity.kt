package com.example.beasiswakuapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.beasiswakuapp.databinding.ActivityFormBeasiswaBinding
import com.google.firebase.firestore.FirebaseFirestore

class FormBeasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormBeasiswaBinding
    private lateinit var db: FirebaseFirestore
    private var editId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBeasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()

        editId = intent.getStringExtra("ID")
        if (editId != null) {
            binding.tvJudulForm.text = "Edit Beasiswa"
            binding.btnSimpan.text = "Perbarui Data"
            binding.etNama.setText(intent.getStringExtra("NAMA"))
            binding.etPenyelenggara.setText(intent.getStringExtra("PENYELENGGARA"))
            binding.etKategori.setText(intent.getStringExtra("KATEGORI"))
            binding.etDeadline.setText(intent.getStringExtra("DEADLINE"))
            binding.etDeskripsi.setText(intent.getStringExtra("DESKRIPSI"))
            binding.etLink.setText(intent.getStringExtra("LINK"))
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val penyelenggara = binding.etPenyelenggara.text.toString().trim()
            val kategori = binding.etKategori.text.toString().trim()
            val deadline = binding.etDeadline.text.toString().trim()
            val deskripsi = binding.etDeskripsi.text.toString().trim()
            val link = binding.etLink.text.toString().trim()

            if (nama.isEmpty() || penyelenggara.isEmpty() || kategori.isEmpty() || deadline.isEmpty()) {
                Toast.makeText(this, "Nama, penyelenggara, kategori, dan deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = hashMapOf(
                "nama" to nama,
                "penyelenggara" to penyelenggara,
                "kategori" to kategori,
                "deadline" to deadline,
                "deskripsi" to deskripsi,
                "linkPendaftaran" to link
            )

            if (editId == null) {
                db.collection("beasiswa").add(data)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Beasiswa berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Gagal menyimpan: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            } else {
                db.collection("beasiswa").document(editId!!).set(data)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Beasiswa berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Gagal memperbarui: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}