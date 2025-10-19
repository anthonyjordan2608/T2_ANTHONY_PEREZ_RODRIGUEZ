package com.example.misfinanzas.ui.registrar

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.misfinanzas.data.entities.Gasto
import com.example.misfinanzas.data.repository.FinanzasRepository
import com.example.misfinanzas.databinding.ActivityRegistrarGastoBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RegistrarGastoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrarGastoBinding
    private lateinit var repository: FinanzasRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrarGastoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = FinanzasRepository(this)
        setupUI()

        // Inicializar con fecha actual
        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.etFecha.setText(fechaActual)
    }

    private fun setupUI() {
        // Listeners
        binding.etMonto.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && binding.etMonto.text.toString() == "0.00") {
                binding.etMonto.setText("")
            }
        }

        binding.etFecha.setOnClickListener {
            showDatePicker()
        }

        binding.etCategoria.setOnClickListener {
            showCategoriaDialog()
        }

        binding.btnGuardar.setOnClickListener {
            guardarGasto()
        }
    }

    private fun guardarGasto() {
        val monto = binding.etMonto.text.toString().toDoubleOrNull() ?: 0.0
        val descripcion = binding.etDescripcion.text.toString()
        val fecha = binding.etFecha.text.toString()
        val categoriaTexto = binding.etCategoria.text.toString()

        // Validaciones básicas
        if (monto <= 0) {
            Snackbar.make(binding.root, "El monto debe ser mayor a 0", Snackbar.LENGTH_LONG).show()
            return
        }

        if (categoriaTexto == "Seleccionar categoría") {
            Snackbar.make(binding.root, "Debe seleccionar una categoría", Snackbar.LENGTH_LONG).show()
            return
        }

        // Obtener ID de categoría seleccionada
        val categoriaId = obtenerIdCategoria(categoriaTexto)

        // VERIFICAR LÍMITE MENSUAL ANTES DE GUARDAR
        val resultadoLimite = repository.verificarLimiteMensual(categoriaId, monto)
        val excedeLimite = resultadoLimite.first
        val totalConNuevoGasto = resultadoLimite.second
        val limiteMensual = resultadoLimite.third

        if (excedeLimite) {
            // Mostrar advertencia pero permitir guardar
            mostrarAdvertenciaLimite(categoriaTexto, totalConNuevoGasto, limiteMensual, monto, descripcion, fecha, categoriaId)
        } else {
            // Guardar directamente
            guardarGastoEnBD(monto, descripcion, fecha, categoriaId)
        }
    }

    private fun mostrarAdvertenciaLimite(
        categoriaTexto: String,
        totalConNuevoGasto: Double,
        limiteMensual: Double,
        monto: Double,
        descripcion: String,
        fecha: String,
        categoriaId: Int
    ) {
        // Extraer solo el nombre de la categoría (sin el ícono)
        val nombreCategoria = categoriaTexto.substringAfter(" ").substringBefore(" -")
        val mensaje = "∆ Has excedido el límite de $nombreCategoria: $${String.format("%.2f", totalConNuevoGasto)} de $${String.format("%.2f", limiteMensual)}"

        AlertDialog.Builder(this)
            .setTitle("Advertencia de Límite")
            .setMessage(mensaje)
            .setPositiveButton("Guardar de todos modos") { dialog, _ ->
                guardarGastoEnBD(monto, descripcion, fecha, categoriaId)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun guardarGastoEnBD(monto: Double, descripcion: String, fecha: String, categoriaId: Int) {
        // Crear objeto Gasto
        val gasto = Gasto(
            monto = monto,
            descripcion = descripcion,
            fecha = fecha,
            categoriaId = categoriaId
        )

        // Guardar en base de datos
        GlobalScope.launch(Dispatchers.IO) {
            try {
                val resultado = repository.insertarGasto(gasto)

                GlobalScope.launch(Dispatchers.Main) {
                    if (resultado > 0) {
                        Snackbar.make(binding.root, "✓ Gasto guardado correctamente", Snackbar.LENGTH_LONG).show()

                        // Limpiar campos
                        binding.etMonto.setText("0.00")
                        binding.etDescripcion.setText("")
                        binding.etCategoria.setText("Seleccionar categoría")

                        // Navegar de vuelta después de 2 segundos
                        binding.root.postDelayed({
                            finish()
                        }, 2000)
                    } else {
                        Snackbar.make(binding.root, "Error al guardar el gasto", Snackbar.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                GlobalScope.launch(Dispatchers.Main) {
                    Snackbar.make(binding.root, "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun obtenerIdCategoria(categoriaTexto: String): Int {
        // Extraer solo el nombre de la categoría (sin el ícono y sin el límite)
        val nombreCategoria = categoriaTexto.substringAfter(" ").substringBefore(" -")
        return when (nombreCategoria) {
            "Alimentación" -> 1
            "Transporte" -> 2
            "Entretenimiento" -> 3
            "Vivienda" -> 4
            "Salud" -> 5
            "Café/Bebidas" -> 6
            "Compras" -> 7
            "Otros" -> 8
            else -> 8
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            // FORMATO CORRECTO: dd/MM/yyyy
            val fechaFormateada = String.format(Locale.getDefault(), "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
            binding.etFecha.setText(fechaFormateada)
        }, year, month, day)

        datePicker.show()
    }

    private fun showCategoriaDialog() {
        val categorias = repository.obtenerCategorias()

        // Crear array con ícono + nombre + límite
        val categoriasConLimite = categorias.map { categoria ->
            "${categoria.icono} ${categoria.nombre} - Límite: $${String.format("%.2f", categoria.limiteMensual)}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Seleccionar categoría")
            .setItems(categoriasConLimite) { _, which ->
                val categoriaSeleccionada = categorias[which]
                binding.etCategoria.setText("${categoriaSeleccionada.icono} ${categoriaSeleccionada.nombre}")
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun ocultarTeclado() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }
}