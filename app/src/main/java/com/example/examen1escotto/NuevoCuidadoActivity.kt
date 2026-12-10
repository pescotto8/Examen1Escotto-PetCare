package com.example.examen1escotto

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.examen1escotto.databinding.ActivityNuevoCuidadoBinding
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

class NuevoCuidadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNuevoCuidadoBinding

    // Ilustraciones disponibles (mismo orden que el array nombres_imagenes de strings.xml)
    private val imagenes = intArrayOf(
        R.drawable.ilustracion_perro,
        R.drawable.ilustracion_gato,
        R.drawable.ilustracion_loro,
        R.drawable.ilustracion_conejo,
        R.drawable.ilustracion_tortuga,
        R.drawable.ilustracion_hamster
    )
    private var imagenSeleccionada: Int? = null
    private var tipoSeleccionado = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNuevoCuidadoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.nuevo_cuidado)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.etTipo.setOnClickListener { elegirTipo() }
        binding.etFecha.setOnClickListener { elegirFecha() }
        binding.etHora.setOnClickListener { elegirHora() }
        binding.btnImagen.setOnClickListener { elegirImagen() }
    }

    private fun elegirTipo() {
        val tipos = resources.getStringArray(R.array.tipos_cuidado)
        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_tipo)
            .setSingleChoiceItems(tipos, tipoSeleccionado) { dialog, which ->
                tipoSeleccionado = which
                binding.etTipo.setText(tipos[which])
                binding.etTipo.error = null
                dialog.dismiss()
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun elegirFecha() {
        val calendario = Calendar.getInstance()
        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, anioElegido, mesElegido, diaElegido ->
            // El mes empieza en 0, por eso se suma 1
            binding.etFecha.setText(String.format("%02d/%02d/%04d", diaElegido, mesElegido + 1, anioElegido))
            binding.etFecha.error = null
        }, anio, mes, dia).show()
    }

    private fun elegirHora() {
        val calendario = Calendar.getInstance()
        val hora = calendario.get(Calendar.HOUR_OF_DAY)
        val minuto = calendario.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, horaElegida, minutoElegido ->
            binding.etHora.setText(String.format("%02d:%02d", horaElegida, minutoElegido))
            binding.etHora.error = null
        }, hora, minuto, true).show()
    }

    private fun elegirImagen() {
        val nombres = resources.getStringArray(R.array.nombres_imagenes)
        AlertDialog.Builder(this)
            .setTitle(R.string.titulo_imagen)
            .setItems(nombres) { _, which ->
                imagenSeleccionada = imagenes[which]
                Glide.with(binding.ivPrevia.context)
                    .load(imagenes[which])
                    .fitCenter()
                    .into(binding.ivPrevia)
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    // Valida los campos obligatorios y, si están todos, devuelve el cuidado a MainActivity
    private fun guardarCuidado() {
        val nombre = binding.etNombre.text.toString().trim()
        val tipo = binding.etTipo.text.toString()
        val fecha = binding.etFecha.text.toString()
        val hora = binding.etHora.text.toString()
        val notas = binding.etNotas.text.toString().trim()
        val imagen = imagenSeleccionada

        when {
            nombre.isEmpty() -> {
                binding.etNombre.error = getString(R.string.error_obligatorio)
                mostrarError(R.string.error_nombre)
            }
            tipo.isEmpty() -> {
                binding.etTipo.error = getString(R.string.error_obligatorio)
                mostrarError(R.string.error_tipo)
            }
            fecha.isEmpty() -> {
                binding.etFecha.error = getString(R.string.error_obligatorio)
                mostrarError(R.string.error_fecha)
            }
            hora.isEmpty() -> {
                binding.etHora.error = getString(R.string.error_obligatorio)
                mostrarError(R.string.error_hora)
            }
            imagen == null -> mostrarError(R.string.error_imagen)
            else -> {
                val cuidado = CuidadoMascota(
                    nombreMascota = nombre,
                    tipoCuidado = tipo,
                    notas = notas,
                    fecha = fecha,
                    hora = hora,
                    imagenRecurso = imagen
                )
                val intent = Intent()
                intent.putExtra(MainActivity.EXTRA_CUIDADO, cuidado)
                setResult(RESULT_OK, intent)
                finish()
            }
        }
    }

    private fun mostrarError(mensaje: Int) {
        Snackbar.make(binding.root, mensaje, Snackbar.LENGTH_LONG).show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_nuevo_cuidado, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_guardar -> {
                guardarCuidado()
                true
            }
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
