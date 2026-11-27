package com.example.agenda

import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var miAgenda: MiAgendaBBDD
    private lateinit var adapter: ContactoAdapter
    private val contactos = ArrayList<Contacto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        miAgenda = MiAgendaBBDD(this)
        adapter = ContactoAdapter(this, contactos)

        val lista = findViewById<ListView>(R.id.listViewContactos)
        lista.adapter = adapter
        lista.emptyView = findViewById(R.id.txtAgendaVacia)
        lista.setOnItemClickListener { _, _, posicion, _ ->
            val pantalla = Intent(this, ContactoActivity::class.java)
            pantalla.putExtra(ContactoActivity.EXTRA_ID, contactos[posicion].id)
            startActivity(pantalla)
        }

        findViewById<Button>(R.id.btnAgregar).setOnClickListener {
            val pantalla = Intent(this, ContactoActivity::class.java)
            startActivity(pantalla)
        }

        ajustarMargenes()
    }

    override fun onResume() {
        super.onResume()
        // También se ejecuta al volver del formulario.
        try {
            val datos = miAgenda.leerContactos()
            contactos.clear()
            contactos.addAll(datos)
            adapter.notifyDataSetChanged()
        } catch (_: SQLiteException) {
            Toast.makeText(this, R.string.error_base_datos, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        miAgenda.close()
        super.onDestroy()
    }

    private fun ajustarMargenes() {
        val contenido = findViewById<View>(R.id.main)
        val izquierda = contenido.paddingLeft
        val arriba = contenido.paddingTop
        val derecha = contenido.paddingRight
        val abajo = contenido.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(contenido) { vista, insets ->
            val margenes = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            vista.setPadding(
                izquierda + margenes.left,
                arriba + margenes.top,
                derecha + margenes.right,
                abajo + margenes.bottom
            )
            insets
        }
    }
}
