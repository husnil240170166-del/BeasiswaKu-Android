package com.example.beasiswakuapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.beasiswakuapp.databinding.ItemBeasiswaBinding

class BeasiswaAdapter(
    private var listBeasiswa: List<Beasiswa>,
    private val onItemClick: (Beasiswa) -> Unit,
    private val onEditClick: (Beasiswa) -> Unit,
    private val onDeleteClick: (Beasiswa) -> Unit
) : RecyclerView.Adapter<BeasiswaAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemBeasiswaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBeasiswaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listBeasiswa[position]
        holder.binding.apply {
            tvNamaBeasiswa.text = item.nama
            tvPenyelenggara.text = item.penyelenggara
            tvKategori.text = item.kategori
            tvDeadline.text = "Deadline: ${item.deadline}"

            root.setOnClickListener { onItemClick(item) }
            btnEdit.setOnClickListener { onEditClick(item) }
            btnHapus.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int = listBeasiswa.size

    fun updateData(newList: List<Beasiswa>) {
        listBeasiswa = newList
        notifyDataSetChanged()
    }
}