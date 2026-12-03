package com.example.beasiswakuapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.beasiswakuapp.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: BeasiswaAdapter
    private val semuaBeasiswa = mutableListOf<Beasiswa>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.tvUserEmail.text = auth.currentUser?.email ?: "-"

        setupRecyclerView()
        setupBottomNavigation()
        loadDataFirestore()

        binding.fabTambah.setOnClickListener {
            startActivity(Intent(this, FormBeasiswaActivity::class.java))
        }

        val logoutAction = {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnLogout.setOnClickListener { logoutAction() }
        binding.btnLogoutProfil.setOnClickListener { logoutAction() }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterData(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    binding.layoutBeranda.visibility = View.VISIBLE
                    binding.layoutProfil.visibility = View.GONE
                    binding.fabTambah.show()
                    true
                }
                R.id.nav_profil -> {
                    binding.layoutBeranda.visibility = View.GONE
                    binding.layoutProfil.visibility = View.VISIBLE
                    binding.fabTambah.hide()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = BeasiswaAdapter(
            listBeasiswa = emptyList(),
            onItemClick = { beasiswa ->
                val intent = Intent(this, DetailBeasiswaActivity::class.java).apply {
                    putExtra("NAMA", beasiswa.nama)
                    putExtra("PENYELENGGARA", beasiswa.penyelenggara)
                    putExtra("KATEGORI", beasiswa.kategori)
                    putExtra("DEADLINE", beasiswa.deadline)
                    putExtra("DESKRIPSI", beasiswa.deskripsi)
                    putExtra("LINK", beasiswa.linkPendaftaran)
                }
                startActivity(intent)
            },
            onEditClick = { beasiswa ->
                val intent = Intent(this, FormBeasiswaActivity::class.java).apply {
                    putExtra("ID", beasiswa.id)
                    putExtra("NAMA", beasiswa.nama)
                    putExtra("PENYELENGGARA", beasiswa.penyelenggara)
                    putExtra("KATEGORI", beasiswa.kategori)
                    putExtra("DEADLINE", beasiswa.deadline)
                    putExtra("DESKRIPSI", beasiswa.deskripsi)
                    putExtra("LINK", beasiswa.linkPendaftaran)
                }
                startActivity(intent)
            },
            onDeleteClick = { beasiswa ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Beasiswa")
                    .setMessage("Yakin ingin menghapus ${beasiswa.nama}?")
                    .setPositiveButton("Hapus") { _, _ ->
                        db.collection("beasiswa").document(beasiswa.id).delete()
                            .addOnSuccessListener {
                                Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvBeasiswa.layoutManager = LinearLayoutManager(this)
        binding.rvBeasiswa.adapter = adapter
    }

    private fun loadDataFirestore() {
        db.collection("beasiswa").addSnapshotListener { snapshots, error ->
            if (error != null) {
                Toast.makeText(this, "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
                return@addSnapshotListener
            }

            semuaBeasiswa.clear()
            snapshots?.forEach { doc ->
                val item = doc.toObject(Beasiswa::class.java).copy(id = doc.id)
                semuaBeasiswa.add(item)
            }

            filterData(binding.etSearch.text.toString())
        }
    }

    private fun filterData(keyword: String) {
        val hasil = if (keyword.isEmpty()) {
            semuaBeasiswa
        } else {
            semuaBeasiswa.filter {
                it.nama.contains(keyword, ignoreCase = true) ||
                        it.kategori.contains(keyword, ignoreCase = true) ||
                        it.penyelenggara.contains(keyword, ignoreCase = true)
            }
        }
        adapter.updateData(hasil)

        if (hasil.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.tvEmpty.text = if (keyword.isNotEmpty()) {
                getString(R.string.empty_search)
            } else {
                getString(R.string.empty_beasiswa)
            }
        } else {
            binding.tvEmpty.visibility = View.GONE
        }
    }
}