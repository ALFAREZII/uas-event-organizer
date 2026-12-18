package com.pripayer.eventorganizer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pripayer.eventorganizer.data.TiketItem
import com.pripayer.eventorganizer.databinding.ItemTiketBinding

class TiketAdapter(
    private var items: List<TiketItem>,
    private val onItemClick: (TiketItem) -> Unit,
    private val onEditClick: (TiketItem) -> Unit,
    private val onDeleteClick: (TiketItem) -> Unit
) : RecyclerView.Adapter<TiketAdapter.TiketViewHolder>() {

    inner class TiketViewHolder(val binding: ItemTiketBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TiketViewHolder {
        val binding = ItemTiketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TiketViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TiketViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvKategori.text = item.kategori
            tvNamaEvent.text = "Event: ${item.namaEvent ?: "-"}"
            tvInfoTiket.text = "Harga: Rp ${item.harga} | Kuota: ${item.kuota}"

            root.setOnClickListener { onItemClick(item) }
            btnEdit.setOnClickListener { onEditClick(item) }
            btnHapus.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<TiketItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}

//Tiket adapter cuman ngejalanin UI tombol" hapus edit kek lain pokok e