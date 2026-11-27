package com.example.agenda

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper

class MiAgendaBBDD(context: Context) : SQLiteOpenHelper(context, "Agenda", null, 1) {
    private val columnas = "id, nombre, cognom, telefono, correo, direccion, fechaN"

    private val sqlCreacion = """
        CREATE TABLE agenda (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            nombre TEXT NOT NULL,
            cognom TEXT NOT NULL,
            telefono TEXT NOT NULL,
            correo TEXT NOT NULL,
            direccion TEXT NOT NULL,
            fechaN TEXT NOT NULL
        );
    """.trimIndent()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(sqlCreacion)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        throw SQLiteException("Falta la migración de la versión $oldVersion a la $newVersion")
    }

    fun leerContactos(): ArrayList<Contacto> {
        val contactos = ArrayList<Contacto>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $columnas FROM agenda ORDER BY id", null)
        try {
            while (cursor.moveToNext()) {
                contactos.add(leerFila(cursor))
            }
        } finally {
            cursor.close()
        }
        return contactos
    }

    fun leerContacto(id: Long): Contacto? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT $columnas FROM agenda WHERE id = ?", arrayOf(id.toString()))
        try {
            if (cursor.moveToFirst()) {
                return leerFila(cursor)
            }
            return null
        } finally {
            cursor.close()
        }
    }

    fun guardarContacto(contacto: Contacto): Boolean {
        val valores = ContentValues()
        valores.put("nombre", contacto.nombre)
        valores.put("cognom", contacto.apellido)
        valores.put("telefono", contacto.telefono)
        valores.put("correo", contacto.correo)
        valores.put("direccion", contacto.direccion)
        valores.put("fechaN", contacto.fechaN)

        val db = writableDatabase
        if (contacto.id == 0L) {
            db.insertOrThrow("agenda", null, valores)
            return true
        }
        val filas = db.update("agenda", valores, "id = ?", arrayOf(contacto.id.toString()))
        return filas == 1
    }

    fun eliminarContacto(id: Long) {
        val db = writableDatabase
        db.delete("agenda", "id = ?", arrayOf(id.toString()))
    }

    private fun leerFila(cursor: Cursor): Contacto {
        return Contacto(
            id = cursor.getLong(0),
            nombre = cursor.getString(1),
            apellido = cursor.getString(2),
            telefono = cursor.getString(3),
            correo = cursor.getString(4),
            direccion = cursor.getString(5),
            fechaN = cursor.getString(6)
        )
    }
}
