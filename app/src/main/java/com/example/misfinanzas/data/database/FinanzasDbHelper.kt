package com.example.misfinanzas.data.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.misfinanzas.data.entities.Categoria
import com.example.misfinanzas.data.entities.Gasto
import java.text.SimpleDateFormat
import java.util.*

class FinanzasDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "mis_finanzas.db"
        const val DATABASE_VERSION = 1

        // Tabla_gastos
        const val TABLE_GASTOS = "gastos"
        const val COLUMN_ID = "id"
        const val COLUMN_MONTO = "monto"
        const val COLUMN_DESCRIPCION = "descripcion"
        const val COLUMN_FECHA = "fecha"
        const val COLUMN_CATEGORIA_ID = "categoria_id"

        // Tabla_categorías
        const val TABLE_CATEGORIAS = "categorias"
        const val COLUMN_NOMBRE = "nombre"
        const val COLUMN_ICONO = "icono"
        const val COLUMN_COLOR = "color"
        const val COLUMN_LIMITE_MENSUAL = "limite_mensual"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Crear tabla de gastos
        val createGastosTable = """
            CREATE TABLE $TABLE_GASTOS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MONTO REAL NOT NULL,
                $COLUMN_DESCRIPCION TEXT,
                $COLUMN_FECHA TEXT NOT NULL,
                $COLUMN_CATEGORIA_ID INTEGER NOT NULL
            )
        """.trimIndent()

        // Crear tabla de categorías
        val createCategoriasTable = """
            CREATE TABLE $TABLE_CATEGORIAS (
                $COLUMN_ID INTEGER PRIMARY KEY,
                $COLUMN_NOMBRE TEXT NOT NULL,
                $COLUMN_ICONO TEXT NOT NULL,
                $COLUMN_COLOR TEXT NOT NULL,
                $COLUMN_LIMITE_MENSUAL REAL NOT NULL
            )
        """.trimIndent()

        db.execSQL(createGastosTable)
        db.execSQL(createCategoriasTable)

        // Insertar_categorías
        insertarCategoriasPredeterminadas(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GASTOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIAS")
        onCreate(db)
    }

    private fun insertarCategoriasPredeterminadas(db: SQLiteDatabase) {
        val categorias = listOf(
            Categoria(1, "Alimentación", "🍕", "Verde", 800.00),
            Categoria(2, "Transporte", "🚗", "Azul", 300.00),
            Categoria(3, "Entretenimiento", "🎬", "Púrpura", 200.00),
            Categoria(4, "Vivienda", "🏠", "Rojo", 1500.00),
            Categoria(5, "Salud", "🏥", "Rojo", 400.00),
            Categoria(6, "Café/Bebidas", "☕", "Café", 150.00),
            Categoria(7, "Compras", "🛍️", "Naranja", 500.00),
            Categoria(8, "Otros", "📦", "Gris", 300.00)
        )

        categorias.forEach { categoria ->
            val values = ContentValues().apply {
                put(COLUMN_ID, categoria.id)
                put(COLUMN_NOMBRE, categoria.nombre)
                put(COLUMN_ICONO, categoria.icono)
                put(COLUMN_COLOR, categoria.color)
                put(COLUMN_LIMITE_MENSUAL, categoria.limiteMensual)
            }
            db.insert(TABLE_CATEGORIAS, null, values)
        }
    }

    // Métodos para gastos
    fun insertarGasto(gasto: Gasto): Long {
        val values = ContentValues().apply {
            put(COLUMN_MONTO, gasto.monto)
            put(COLUMN_DESCRIPCION, gasto.descripcion)
            put(COLUMN_FECHA, gasto.fecha)
            put(COLUMN_CATEGORIA_ID, gasto.categoriaId)
        }
        return writableDatabase.insert(TABLE_GASTOS, null, values)
    }

    fun obtenerGastos(): List<Gasto> {
        val gastos = mutableListOf<Gasto>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_GASTOS,
            null, null, null, null, null,
            "$COLUMN_FECHA DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val gasto = Gasto(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    monto = it.getDouble(it.getColumnIndexOrThrow(COLUMN_MONTO)),
                    descripcion = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPCION)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COLUMN_FECHA)),
                    categoriaId = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORIA_ID))
                )
                gastos.add(gasto)
            }
        }
        return gastos
    }

    fun eliminarGasto(id: Int): Int {
        return writableDatabase.delete(TABLE_GASTOS, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    // Métodos para categorías
    fun obtenerCategorias(): List<Categoria> {
        val categorias = mutableListOf<Categoria>()
        val db = readableDatabase
        val cursor = db.query(TABLE_CATEGORIAS, null, null, null, null, null, null)

        cursor.use {
            while (it.moveToNext()) {
                val categoria = Categoria(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    nombre = it.getString(it.getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    icono = it.getString(it.getColumnIndexOrThrow(COLUMN_ICONO)),
                    color = it.getString(it.getColumnIndexOrThrow(COLUMN_COLOR)),
                    limiteMensual = it.getDouble(it.getColumnIndexOrThrow(COLUMN_LIMITE_MENSUAL))
                )
                categorias.add(categoria)
            }
        }
        return categorias
    }

    fun obtenerTotalMensualPorCategoria(categoriaId: Int, mes: String, ano: String): Double {
        val db = readableDatabase
        var total = 0.0

        // Consulta para sumar gastos del mes específico por categoría
        val query = """
            SELECT SUM($COLUMN_MONTO) as total 
            FROM $TABLE_GASTOS 
            WHERE $COLUMN_CATEGORIA_ID = ? 
            AND $COLUMN_FECHA LIKE ?
        """.trimIndent()

        // Formato de fecha: dd/MM/yyyy -> buscamos por mes y año
        val fechaPattern = "__/${mes}/$ano"

        val cursor = db.rawQuery(query, arrayOf(categoriaId.toString(), fechaPattern))

        cursor.use {
            if (it.moveToFirst()) {
                total = it.getDouble(it.getColumnIndexOrThrow("total"))
            }
        }

        return total
    }

    // MÉTODOS DE FILTROS - AGREGADOS

    // Obtener gastos de esta semana - VERSIÓN CORREGIDA
    fun obtenerGastosEstaSemana(): List<Gasto> {
        val gastos = mutableListOf<Gasto>()

        // Obtener todos los gastos
        val todosLosGastos = obtenerGastos()

        // Obtener número de semana y año actual
        val calendar = Calendar.getInstance()
        val semanaActual = calendar.get(Calendar.WEEK_OF_YEAR)
        val anoActual = calendar.get(Calendar.YEAR)

        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        // Filtrar gastos que sean de la misma semana y año
        return todosLosGastos.filter { gasto ->
            try {
                val fechaGasto = sdf.parse(gasto.fecha)
                val calGasto = Calendar.getInstance().apply { time = fechaGasto }

                val semanaGasto = calGasto.get(Calendar.WEEK_OF_YEAR)
                val anoGasto = calGasto.get(Calendar.YEAR)

                // Verificar si es de la misma semana
                semanaGasto == semanaActual && anoGasto == anoActual
            } catch (e: Exception) {
                false
            }
        }
    }

    // Obtener gastos por categoría
    fun obtenerGastosPorCategoria(categoriaId: Int): List<Gasto> {
        val gastos = mutableListOf<Gasto>()
        val db = readableDatabase

        val cursor = db.query(
            TABLE_GASTOS,
            null,
            "$COLUMN_CATEGORIA_ID = ?",
            arrayOf(categoriaId.toString()),
            null, null,
            "$COLUMN_FECHA DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val gasto = Gasto(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    monto = it.getDouble(it.getColumnIndexOrThrow(COLUMN_MONTO)),
                    descripcion = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPCION)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COLUMN_FECHA)),
                    categoriaId = it.getInt(it.getColumnIndexOrThrow(COLUMN_CATEGORIA_ID))
                )
                gastos.add(gasto)
            }
        }
        return gastos
    }

    // MÉTODO DE DEBUG - para verificar qué está pasando
    fun debugGastosEstaSemana(): String {
        val todosLosGastos = obtenerGastos()
        val gastosEstaSemana = obtenerGastosEstaSemana()

        val calendar = Calendar.getInstance()
        val semanaActual = calendar.get(Calendar.WEEK_OF_YEAR)
        val anoActual = calendar.get(Calendar.YEAR)

        return "DEBUG:\n" +
                "Total gastos: ${todosLosGastos.size}\n" +
                "Gastos esta semana: ${gastosEstaSemana.size}\n" +
                "Semana actual: $semanaActual, Año: $anoActual\n" +
                "Fechas de gastos esta semana:\n" +
                gastosEstaSemana.joinToString("\n") { "- ${it.descripcion}: ${it.fecha}" }
    }
}