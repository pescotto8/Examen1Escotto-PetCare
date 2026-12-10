package com.example.examen1escotto

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.examen1escotto.databinding.ActivityCuidadoDetalleBinding
import com.google.android.material.snackbar.Snackbar

class CuidadoDetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCuidadoDetalleBinding
    private lateinit var cuidado: CuidadoMascota

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityCuidadoDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.detalle_cuidado)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Cuidado seleccionado en el listado
        val recibido = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(MainActivity.EXTRA_CUIDADO, CuidadoMascota::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(MainActivity.EXTRA_CUIDADO) as? CuidadoMascota
        }
        if (recibido == null) {
            finish()
            return
        }
        cuidado = recibido

        mostrarDatos()
        binding.btnCambiarEstado.setOnClickListener { confirmarCambioEstado() }
    }

    private fun mostrarDatos() {
        binding.tvNombre.text = cuidado.nombreMascota
        binding.tvTipo.text = cuidado.tipoCuidado
        binding.tvFecha.text = cuidado.fecha
        binding.tvHora.text = cuidado.hora
        binding.tvTipoValor.text = cuidado.tipoCuidado
        binding.tvNotas.text = cuidado.notas.ifEmpty { getString(R.string.sin_notas) }

        when (cuidado.realizado) {
            true -> {
                binding.tvEstado.text = getString(R.string.realizado)
                binding.tvEstado.setBackgroundResource(R.drawable.bg_estado_realizado)
                binding.tvEstado.setTextColor(ContextCompat.getColor(this, R.color.pet_on_done_container))
                binding.btnCambiarEstado.text = getString(R.string.marcar_pendiente)
            }
            false -> {
                binding.tvEstado.text = getString(R.string.pendiente)
                binding.tvEstado.setBackgroundResource(R.drawable.bg_estado_pendiente)
                binding.tvEstado.setTextColor(ContextCompat.getColor(this, R.color.pet_on_pending_container))
                binding.btnCambiarEstado.text = getString(R.string.marcar_realizado)
            }
        }

        Glide.with(binding.ivCuidado.context)
            .load(cuidado.imagenRecurso)
            .fitCenter()
            .placeholder(R.drawable.bg_hero_placeholder)
            .error(R.drawable.ic_pets)
            .into(binding.ivCuidado)
    }

    // Pide confirmación antes de cambiar el estado entre Pendiente y Realizado
    private fun confirmarCambioEstado() {
        val nuevoEstado = when (cuidado.realizado) {
            true -> getString(R.string.pendiente)
            false -> getString(R.string.realizado)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.confirmar_cambio)
            .setMessage(getString(R.string.confirmar_cambio_mensaje, cuidado.nombreMascota, nuevoEstado))
            .setPositiveButton(R.string.aceptar) { _, _ ->
                cuidado = cuidado.copy(realizado = !cuidado.realizado)
                mostrarDatos()

                // Devuelve el registro actualizado a MainActivity
                val intent = Intent()
                intent.putExtra(MainActivity.EXTRA_CUIDADO, cuidado)
                setResult(RESULT_OK, intent)

                Snackbar.make(
                    binding.root,
                    getString(R.string.estado_actualizado, nuevoEstado),
                    Snackbar.LENGTH_LONG
                ).show()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
