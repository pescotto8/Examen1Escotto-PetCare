package com.example.examen1escotto

import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.example.examen1escotto.databinding.ItemCuidadoBinding

class CuidadoViewHolder(private val binding: ItemCuidadoBinding) : ViewHolder(binding.root) {

    fun render(cuidado: CuidadoMascota, onClickListener: (CuidadoMascota) -> Unit) {
        val context = binding.root.context

        binding.tvNombre.text = cuidado.nombreMascota
        binding.tvTipo.text = cuidado.tipoCuidado
        binding.tvFecha.text = cuidado.fecha
        binding.tvHora.text = cuidado.hora

        // Estado: Pendiente o Realizado, cada uno con su color
        when (cuidado.realizado) {
            true -> {
                binding.tvEstado.text = context.getString(R.string.realizado)
                binding.tvEstado.setBackgroundResource(R.drawable.bg_estado_realizado)
                binding.tvEstado.setTextColor(ContextCompat.getColor(context, R.color.pet_on_done_container))
            }
            false -> {
                binding.tvEstado.text = context.getString(R.string.pendiente)
                binding.tvEstado.setBackgroundResource(R.drawable.bg_estado_pendiente)
                binding.tvEstado.setTextColor(ContextCompat.getColor(context, R.color.pet_on_pending_container))
            }
        }

        Glide.with(binding.ivCuidado.context)
            .load(cuidado.imagenRecurso)
            .fitCenter()
            .placeholder(R.drawable.bg_thumb_placeholder)
            .error(R.drawable.ic_pets)
            .into(binding.ivCuidado)

        binding.root.setOnClickListener { onClickListener(cuidado) }
    }
}
