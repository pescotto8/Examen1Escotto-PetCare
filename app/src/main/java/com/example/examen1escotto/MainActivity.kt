package com.example.examen1escotto

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.examen1escotto.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var adapter: CuidadoAdapter
    private var listaCuidados: MutableList<CuidadoMascota> = CuidadoProvider.cuidados

    // Recibe el nuevo cuidado creado en NuevoCuidadoActivity
    private val nuevoCuidadoLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val cuidado = obtenerCuidado(result.data)
                if (cuidado != null) {
                    CuidadoProvider.insertar(cuidado)
                    actualizarLista()
                    Snackbar.make(
                        binding.root,
                        getString(R.string.cuidado_anadido, cuidado.nombreMascota),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }

    // Recibe el cuidado con el estado actualizado desde CuidadoDetalleActivity
    private val detalleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val cuidado = obtenerCuidado(result.data)
                if (cuidado != null) {
                    CuidadoProvider.actualizar(cuidado)
                    actualizarLista()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)

        CuidadoProvider.inicializarDatosEjemplo()
        initRecyclerView()
        initSwipeRefresh()
    }

    private fun initRecyclerView() {
        layoutManager = LinearLayoutManager(this)
        adapter = CuidadoAdapter { cuidado -> onItemSelected(cuidado) }
        binding.rvCuidados.layoutManager = layoutManager
        binding.rvCuidados.setHasFixedSize(true)
        binding.rvCuidados.itemAnimator = DefaultItemAnimator()
        binding.rvCuidados.adapter = adapter
        actualizarLista()
    }

    private fun initSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.pet_primary, R.color.pet_secondary)
        binding.swipeRefresh.setOnRefreshListener {
            CuidadoProvider.ordenar()
            actualizarLista()
            binding.rvCuidados.scrollToPosition(0)
            binding.swipeRefresh.isRefreshing = false
            Snackbar.make(binding.root, R.string.cuidados_ordenados, Snackbar.LENGTH_SHORT).show()
        }
    }

    // Envía una copia de la lista al adapter y actualiza el resumen de la Toolbar
    private fun actualizarLista() {
        adapter.submitList(listaCuidados.toList())
        val pendientes = listaCuidados.count { !it.realizado }
        val realizados = listaCuidados.size - pendientes
        supportActionBar?.subtitle = getString(R.string.resumen_estados, pendientes, realizados)
        binding.tvVacio.visibility = if (listaCuidados.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun onItemSelected(cuidado: CuidadoMascota) {
        val intent = Intent(this, CuidadoDetalleActivity::class.java)
        intent.putExtra(EXTRA_CUIDADO, cuidado)
        detalleLauncher.launch(intent)
    }

    private fun addCuidado() {
        val intent = Intent(this, NuevoCuidadoActivity::class.java)
        nuevoCuidadoLauncher.launch(intent)
    }

    private fun obtenerCuidado(intent: Intent?): CuidadoMascota? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getSerializableExtra(EXTRA_CUIDADO, CuidadoMascota::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getSerializableExtra(EXTRA_CUIDADO) as? CuidadoMascota
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_anadir -> {
                addCuidado()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        const val EXTRA_CUIDADO = "cuidado"
    }
}
