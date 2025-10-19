package com.example.misfinanzas.ui.gastos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.misfinanzas.data.entities.Categoria
import com.example.misfinanzas.data.entities.Gasto
import com.example.misfinanzas.databinding.ItemGastoBinding

class GastosAdapter(
    private val onItemClick: (Gasto) -> Unit,
    private val onItemLongClick: (Gasto) -> Unit
) : RecyclerView.Adapter<GastosAdapter.GastoViewHolder>() {

    private var gastos: List<Gasto> = emptyList()
    private var categorias: List<Categoria> = emptyList()

    fun actualizarDatos(gastos: List<Gasto>, categorias: List<Categoria>) {
        this.gastos = gastos
        this.categorias = categorias
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val binding = ItemGastoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GastoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        val gasto = gastos[position]
        val categoria = categorias.find { it.id == gasto.categoriaId }
        holder.bind(gasto, categoria)
    }

    override fun getItemCount(): Int = gastos.size

    inner class GastoViewHolder(private val binding: ItemGastoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(gastos[position])
                }
            }

            binding.root.setOnLongClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemLongClick(gastos[position])
                    true
                } else {
                    false
                }
            }
        }

        fun bind(gasto: Gasto, categoria: Categoria?) {
            // Descripción (usar nombre de categoría si no hay descripción)
            binding.tvDescripcion.text = gasto.descripcion.ifEmpty {
                categoria?.nombre ?: "Gasto sin descripción"
            }

            // Fecha
            binding.tvFecha.text = gasto.fecha

            // Monto (en rojo como pide la documentación)
            binding.tvMonto.text = "-$${String.format("%.2f", gasto.monto)}"
            binding.tvMonto.setTextColor(ContextCompat.getColor(binding.root.context, com.example.misfinanzas.R.color.error_red))

            // Ícono de categoría
            binding.tvIcono.text = categoria?.icono ?: "💰"

            // Color de fondo del ícono según la categoría
            val colorRes = when (categoria?.color) {
                "Verde" -> com.example.misfinanzas.R.color.success_green
                "Azul" -> com.example.misfinanzas.R.color.primary_blue
                "Púrpura" -> com.example.misfinanzas.R.color.purple_500
                "Rojo" -> com.example.misfinanzas.R.color.error_red
                "Café" -> com.example.misfinanzas.R.color.brown
                "Naranja" -> com.example.misfinanzas.R.color.warning_orange
                "Gris" -> com.example.misfinanzas.R.color.text_light
                else -> com.example.misfinanzas.R.color.primary_light_blue
            }

            binding.tvIcono.setBackgroundColor(ContextCompat.getColor(binding.root.context, colorRes))
        }
    }
}