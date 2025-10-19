package com.example.misfinanzas

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.misfinanzas.databinding.ActivityMainBinding
import com.example.misfinanzas.ui.gastos.MisGastosActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Navegar directamente a MisGastosActivity después de un breve delay
        binding.root.postDelayed({
            startActivity(Intent(this, MisGastosActivity::class.java))
            finish()
        }, 1000) // 1 segundo de delay para mostrar el splash
    }
}