package com.example.misfinanzas.ui.gastos

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.misfinanzas.data.entities.Gasto
import com.example.misfinanzas.data.repository.FinanzasRepository
import com.example.misfinanzas.databinding.ActivityMisGastosBinding
import com.example.misfinanzas.ui.dialogs.BottomSheetEliminarGasto
import com.example.misfinanzas.ui.registrar.RegistrarGastoActivity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MisGastosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMisGastosBinding
    private lateinit var repository: FinanzasRepository
    private lateinit var gastosAdapter: GastosAdapter

    // Estado de filtros
    private var filtroActual: Filtro = Filtro.TODOS
    private var categoriaFiltro: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMisGastosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = FinanzasRepository(this)
        setupUI()
        cargarGastos()
    }

    private fun setupUI() {
        // Configurar RecyclerView
        gastosAdapter = GastosAdapter(
            onItemClick = { gasto ->
                mostrarDetallesGasto(gasto)
            },
            onItemLongClick = { gasto ->
                mostrarOpcionesEliminar(gasto)
            }
        )

        binding.rvGastos.apply {
            layoutManager = LinearLayoutManager(this@MisGastosActivity)
            adapter = gastosAdapter
        }

        // FAB para agregar nuevo gasto
        binding.fabAgregar.setOnClickListener {
            startActivity(Intent(this, RegistrarGastoActivity::class.java))
        }

        // Botones de filtro - IMPLEMENTADOS
        binding.btnEstaSemana.setOnClickListener {
            aplicarFiltroEstaSemana()
        }

        binding.btnCategoria.setOnClickListener {
            mostrarDialogoCategorias()
        }

        // Botón para quitar filtros (oculto inicialmente)
        binding.btnQuitarFiltros.visibility = View.GONE
        binding.btnQuitarFiltros.setOnClickListener {
            quitarFiltros()
        }
    }

    private fun cargarGastos() {
        GlobalScope.launch(Dispatchers.IO) {
            val gastos = when (filtroActual) {
                Filtro.TODOS -> repository.obtenerTodosLosGastos()
                Filtro.ESTA_SEMANA -> repository.obtenerGastosEstaSemana()
                Filtro.POR_CATEGORIA -> repository.obtenerGastosPorCategoria(categoriaFiltro)
            }

            val categorias = repository.obtenerCategorias()

            withContext(Dispatchers.Main) {
                gastosAdapter.actualizarDatos(gastos, categorias)
                actualizarTotal(gastos)
                actualizarInterfazFiltros()

                // Mostrar mensaje si no hay gastos
                if (gastos.isEmpty()) {
                    Snackbar.make(binding.root, getMensajeSinGastos(), Snackbar.LENGTH_SHORT).show()
                }

                // DEBUG: Mostrar información del filtro
                mostrarDebugInfo(gastos)
            }
        }
    }

    private fun mostrarDebugInfo(gastos: List<Gasto>) {
        // Solo para debugging - puedes quitar esto después
        println("DEBUG - Filtro: $filtroActual, Gastos encontrados: ${gastos.size}")
        gastos.forEach { gasto ->
            println("DEBUG - Gasto: ${gasto.descripcion} - ${gasto.fecha} - $${gasto.monto}")
        }
    }

    private fun getMensajeSinGastos(): String {
        return when (filtroActual) {
            Filtro.TODOS -> "No hay gastos registrados. ¡Agrega el primero!"
            Filtro.ESTA_SEMANA -> "No hay gastos esta semana"
            Filtro.POR_CATEGORIA -> {
                val categoria = repository.obtenerCategoriaPorId(categoriaFiltro)
                "No hay gastos en ${categoria?.nombre ?: "esta categoría"}"
            }
        }
    }

    private fun aplicarFiltroEstaSemana() {
        filtroActual = Filtro.ESTA_SEMANA
        categoriaFiltro = -1

        // DEBUG: Mostrar información temporal
        mostrarDebugFiltroSemana()

        cargarGastos()

        // Cambiar estilo del botón para mostrar que está activo
        binding.btnEstaSemana.setBackgroundColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
        binding.btnEstaSemana.setTextColor(ContextCompat.getColor(this, android.R.color.white))

        binding.btnCategoria.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
        binding.btnCategoria.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
        binding.btnCategoria.text = "Categoría" // Resetear texto
    }

    private fun mostrarDebugFiltroSemana() {
        GlobalScope.launch(Dispatchers.IO) {
            val todosGastos = repository.obtenerTodosLosGastos()
            val gastosSemana = repository.obtenerGastosEstaSemana()

            withContext(Dispatchers.Main) {
                val mensaje = "Filtro 'Esta semana' aplicado\n" +
                        "Total gastos: ${todosGastos.size}\n" +
                        "Gastos esta semana: ${gastosSemana.size}"

                // Mostrar toast de debug (puedes quitar esto después)
                android.widget.Toast.makeText(
                    this@MisGastosActivity,
                    mensaje,
                    android.widget.Toast.LENGTH_SHORT
                ).show()

                // También mostrar en log
                println("DEBUG: $mensaje")
                gastosSemana.forEach { gasto ->
                    println("DEBUG - Gasto esta semana: ${gasto.descripcion} - ${gasto.fecha}")
                }
            }
        }
    }

    private fun mostrarDialogoCategorias() {
        val categorias = repository.obtenerCategorias()

        val nombresCategorias = categorias.map { it.nombre }.toTypedArray()

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Filtrar por categoría")
            .setItems(nombresCategorias) { _, which ->
                val categoriaSeleccionada = categorias[which]
                aplicarFiltroCategoria(categoriaSeleccionada.id, categoriaSeleccionada.nombre)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun aplicarFiltroCategoria(categoriaId: Int, nombreCategoria: String) {
        filtroActual = Filtro.POR_CATEGORIA
        categoriaFiltro = categoriaId
        cargarGastos()

        // Cambiar texto del botón categoría para mostrar cuál está seleccionada
        binding.btnCategoria.text = nombreCategoria
        binding.btnCategoria.setBackgroundColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
        binding.btnCategoria.setTextColor(ContextCompat.getColor(this, android.R.color.white))

        binding.btnEstaSemana.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
        binding.btnEstaSemana.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
        binding.btnEstaSemana.text = "Esta semana" // Resetear texto
    }

    private fun quitarFiltros() {
        filtroActual = Filtro.TODOS
        categoriaFiltro = -1
        cargarGastos()

        // Restaurar botones a estado normal
        binding.btnEstaSemana.text = "Esta semana"
        binding.btnCategoria.text = "Categoría"

        binding.btnEstaSemana.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
        binding.btnEstaSemana.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))

        binding.btnCategoria.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
        binding.btnCategoria.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))

        binding.btnQuitarFiltros.visibility = View.GONE
    }

    private fun actualizarInterfazFiltros() {
        // Mostrar botón de quitar filtros si hay algún filtro activo
        val hayFiltroActivo = filtroActual != Filtro.TODOS
        binding.btnQuitarFiltros.visibility = if (hayFiltroActivo) View.VISIBLE else View.GONE

        // Actualizar colores de los botones según el filtro activo
        when (filtroActual) {
            Filtro.ESTA_SEMANA -> {
                binding.btnEstaSemana.setBackgroundColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
                binding.btnEstaSemana.setTextColor(ContextCompat.getColor(this, android.R.color.white))
                binding.btnCategoria.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
                binding.btnCategoria.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
            }
            Filtro.POR_CATEGORIA -> {
                binding.btnCategoria.setBackgroundColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
                binding.btnCategoria.setTextColor(ContextCompat.getColor(this, android.R.color.white))
                binding.btnEstaSemana.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
                binding.btnEstaSemana.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
            }
            Filtro.TODOS -> {
                binding.btnEstaSemana.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
                binding.btnEstaSemana.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
                binding.btnCategoria.setBackgroundColor(ContextCompat.getColor(this, android.R.color.transparent))
                binding.btnCategoria.setTextColor(ContextCompat.getColor(this, com.example.misfinanzas.R.color.primary_blue))
            }
        }
    }

    private fun actualizarTotal(gastos: List<Gasto>) {
        val total = gastos.sumOf { it.monto }
        binding.tvTotal.text = "Total: -$${String.format("%.2f", total)}"
    }

    private fun mostrarDetallesGasto(gasto: Gasto) {
        // Por implementar - mostrar BottomSheet con detalles
        Snackbar.make(binding.root, "Gasto: ${gasto.descripcion}", Snackbar.LENGTH_SHORT).show()
    }

    private fun mostrarOpcionesEliminar(gasto: Gasto) {
        val bottomSheet = BottomSheetEliminarGasto().apply {
            setGasto(gasto)
            setOnEliminarClickListener { gastoEliminar ->
                mostrarDialogoConfirmacionEliminar(gastoEliminar)
            }
        }
        bottomSheet.show(supportFragmentManager, BottomSheetEliminarGasto.TAG)
    }

    private fun mostrarDialogoConfirmacionEliminar(gasto: Gasto) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Eliminar gasto")
            .setMessage("¿Estás seguro de que quieres eliminar este gasto de $${String.format("%.2f", gasto.monto)}?")
            .setPositiveButton("Eliminar") { dialog, _ ->
                eliminarGasto(gasto)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarGasto(gasto: Gasto) {
        GlobalScope.launch(Dispatchers.IO) {
            val resultado = repository.eliminarGasto(gasto.id)

            withContext(Dispatchers.Main) {
                if (resultado > 0) {
                    cargarGastos() // Recargar la lista
                    mostrarSnackbarDeshacer(gasto)
                } else {
                    Snackbar.make(
                        binding.root,
                        "Error al eliminar el gasto",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun mostrarSnackbarDeshacer(gastoEliminado: Gasto) {
        val snackbar = Snackbar.make(
            binding.root,
            "🗑️ Gasto eliminado",
            Snackbar.LENGTH_LONG
        )

        snackbar.setAction("DESHACER") {
            GlobalScope.launch(Dispatchers.IO) {
                repository.insertarGasto(gastoEliminado)
                withContext(Dispatchers.Main) {
                    cargarGastos()
                    Snackbar.make(binding.root, "✓ Gasto restaurado", Snackbar.LENGTH_SHORT).show()
                }
            }
        }

        snackbar.show()
    }

    override fun onResume() {
        super.onResume()
        // Recargar gastos cuando la actividad se reanude
        cargarGastos()
    }

    // Enum para los tipos de filtro
    private enum class Filtro {
        TODOS, ESTA_SEMANA, POR_CATEGORIA
    }

    private fun mostrarResumenCategorias(gastos: List<Gasto>) {
        val resumen = gastos.groupBy { it.categoriaId }
            .mapValues { (_, gastosCategoria) -> gastosCategoria.sumOf { it.monto } }

        // Podrías mostrar esto en un CardView adicional
        println("Resumen por categoría: $resumen")
    }
}