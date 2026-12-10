package com.example.examen1escotto

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.examen1escotto.databinding.ItemCuidadoBinding

class CuidadoAdapter(private val onClickListener: (CuidadoMascota) -> Unit) :
    ListAdapter<CuidadoMascota, CuidadoViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CuidadoViewHolder {
        val binding = ItemCuidadoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CuidadoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CuidadoViewHolder, position: Int) {
        holder.render(getItem(position), onClickListener)
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CuidadoMascota>() {
            override fun areItemsTheSame(oldItem: CuidadoMascota, newItem: CuidadoMascota): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: CuidadoMascota, newItem: CuidadoMascota): Boolean {
                return oldItem == newItem
            }
        }
    }
}
