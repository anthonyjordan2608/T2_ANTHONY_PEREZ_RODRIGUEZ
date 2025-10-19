package com.example.misfinanzas.ui.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.misfinanzas.data.entities.Gasto
import com.example.misfinanzas.databinding.BottomSheetEliminarGastoBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class BottomSheetEliminarGasto : BottomSheetDialogFragment() {

    private lateinit var binding: BottomSheetEliminarGastoBinding
    private var gasto: Gasto? = null
    private var onEliminarClickListener: ((Gasto) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = BottomSheetEliminarGastoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        gasto?.let { gasto ->
            binding.tvDescripcionGasto.text =
                if (gasto.descripcion.isNotEmpty()) gasto.descripcion
                else "Gasto de $${String.format("%.2f", gasto.monto)}"
        }
    }

    private fun setupListeners() {
        binding.btnEliminar.setOnClickListener {
            gasto?.let { gasto ->
                onEliminarClickListener?.invoke(gasto)
                dismiss()
            }
        }

        binding.btnCancelar.setOnClickListener {
            dismiss()
        }
    }

    fun setGasto(gasto: Gasto) {
        this.gasto = gasto
    }

    fun setOnEliminarClickListener(listener: (Gasto) -> Unit) {
        this.onEliminarClickListener = listener
    }

    companion object {
        const val TAG = "BottomSheetEliminarGasto"
    }
}

