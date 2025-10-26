package com.example.desafio3

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.desafio3.data.RealtimeDatabaseService

class MisAplicacionesActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AplicacionesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mis_aplicaciones)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        auth = FirebaseAuth.getInstance()
        recyclerView = findViewById(R.id.rvAplicaciones)

        setupRecyclerView()
        loadAplicaciones()
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = AplicacionesAdapter(emptyList())
        recyclerView.adapter = adapter
    }

    private fun loadAplicaciones() {
        val userId = auth.currentUser?.uid
        if (userId.isNullOrEmpty()) {
            Toast.makeText(this, "Error: ID de usuario no disponible", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("MisAplicaciones", "Cargando aplicaciones para usuario: $userId")

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val aplicaciones = RealtimeDatabaseService.obtenerSolicitudesPorCandidato(userId)
                Log.d("MisAplicaciones", "Aplicaciones encontradas: ${aplicaciones.size}")

                runOnUiThread {
                    adapter.updateData(aplicaciones)
                    if (aplicaciones.isEmpty()) {
                        Toast.makeText(this@MisAplicacionesActivity, "No has aplicado a ninguna oferta", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MisAplicacionesActivity, "${aplicaciones.size} aplicaciones encontradas", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("MisAplicaciones", "Error: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@MisAplicacionesActivity, "Error cargando aplicaciones: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}