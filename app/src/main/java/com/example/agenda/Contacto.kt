package com.example.agenda

class Contacto(
    val nombre: String,
    val apellido: String,
    val telefono: String,
    val correo: String,
    val direccion: String,
    val fechaN: String,
    val id: Long = 0L
) {
    fun nombreCompleto(): String {
        if (apellido.isEmpty()) {
            return nombre
        }
        return "$nombre $apellido"
    }
}
