package com.example.beasiswakuapp

data class Beasiswa(
    val id: String = "",
    val nama: String = "",
    val penyelenggara: String = "",
    val kategori: String = "", // Contoh: S1, S2, Dalam Negeri, Luar Negeri
    val deadline: String = "",
    val deskripsi: String = "",
    val linkPendaftaran: String = ""
)