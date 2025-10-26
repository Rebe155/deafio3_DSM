package com.example.desafio3

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.desafio3.data.RealtimeDatabaseService
import com.example.desafio3.model.Job
import com.example.desafio3.network.ApiClient

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var recyclerView: RecyclerView
    private var userRol: String = ""
    private var userName: String = ""
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById(R.id.toolbar))

        auth = FirebaseAuth.getInstance()
        recyclerView = findViewById(R.id.rvOfertas)

        val currentUser = auth.currentUser
        if (currentUser == null) {
            redirectToLogin()
            return
        }

        userId = currentUser.uid
        loadUserData(userId)
    }

    private fun loadUserData(userId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val usuario = RealtimeDatabaseService.obtenerUsuario(userId)
                runOnUiThread {
                    if (usuario != null) {
                        userRol = usuario.rol
                        userName = "${usuario.nombre} ${usuario.apellido}"
                        setupUI(usuario.rol, userName)
                        setupRecyclerViewAndLoadJobs()
                    } else {
                        Toast.makeText(this@MainActivity, "Error al cargar información del usuario", Toast.LENGTH_SHORT).show()
                        redirectToLogin()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    redirectToLogin()
                }
            }
        }
    }

    private fun setupUI(rol: String, nombre: String) {
        val welcomeText = findViewById<android.widget.TextView>(R.id.tvWelcome)
        when (rol) {
            "Entrevistador" -> welcomeText.text = "Bienvenido Entrevistador: $nombre"
            "Candidato" -> welcomeText.text = "Bienvenido Candidato: $nombre"
            else -> welcomeText.text = "Bienvenido: $nombre"
        }
        supportActionBar?.title = "Desafio 3 - $rol"
    }

    private fun setupRecyclerViewAndLoadJobs() {
        recyclerView.layoutManager = LinearLayoutManager(this)

        if (userRol == "Entrevistador") {
            setupEntrevistadorRecyclerView()
        } else {
            setupCandidatoRecyclerView()
        }

        loadJobs()
    }

    private fun setupCandidatoRecyclerView() {
        val adapter = OfertasAdapter(emptyList(),
            onItemClick = { job -> onJobItemClick(job) },
            onApplyClick = { job -> onApplyJob(job) }
        )
        recyclerView.adapter = adapter
    }

    private fun setupEntrevistadorRecyclerView() {
        val adapter = OfertasEntrevistadorAdapter(emptyList()) { job ->
            onJobItemClick(job)
        }
        recyclerView.adapter = adapter
    }

    private fun loadJobs() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jobs = ApiClient.service.getJobs()
                runOnUiThread {
                    when (val adapter = recyclerView.adapter) {
                        is OfertasAdapter -> adapter.updateData(jobs)
                        is OfertasEntrevistadorAdapter -> adapter.updateData(jobs)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Error cargando ofertas: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun onJobItemClick(job: Job) {
        if (userRol == "Candidato") {
            val dialog = DetallesOfertaDialog(job, userRol) { jobToApply ->
                onApplyJob(jobToApply)
            }
            dialog.show(supportFragmentManager, "DetallesOfertaDialog")
        } else if (userRol == "Entrevistador") {
            mostrarCandidatosParaOferta(job)
        }
    }

    private fun mostrarCandidatosParaOferta(job: Job) {
        val dialog = CandidatosDialog(job.id.toString(), job.puesto)
        dialog.show(supportFragmentManager, "CandidatosDialog")
    }

    private fun onApplyJob(job: Job) {
        if (userId.isEmpty()) {
            Toast.makeText(this, "Error: No se pudo identificar al usuario", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val aplicacionesExistentes = RealtimeDatabaseService.obtenerSolicitudesPorCandidato(userId)
                val yaAplico = aplicacionesExistentes.any { it.ofertaId == job.id.toString() }

                runOnUiThread {
                    if (yaAplico) {
                        Toast.makeText(this@MainActivity, "Ya has aplicado a esta oferta", Toast.LENGTH_LONG).show()
                    } else {
                        enviarAplicacion(job)
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Error al verificar aplicaciones: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun enviarAplicacion(job: Job) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val aplicacionId = "${userId}_${job.id}_${System.currentTimeMillis()}"

                val aplicacion = com.example.desafio3.data.SolicitudTrabajo(
                    id = aplicacionId,
                    candidatoId = userId,
                    ofertaId = job.id.toString(),
                    resultado = "Pendiente",
                    fechaAplicacion = System.currentTimeMillis(),
                    observaciones = "Postuló a ${job.puesto} en ${job.empresa}"
                )

                Log.d("MainActivity", "Intentando guardar aplicación: $aplicacionId")
                val exito = RealtimeDatabaseService.guardarSolicitudTrabajo(aplicacion)

                runOnUiThread {
                    if (exito) {
                        Toast.makeText(this@MainActivity, "¡Aplicación enviada a ${job.puesto}!", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@MainActivity, "Error al enviar la aplicación", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error al aplicar: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Error al aplicar: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_my_applications -> {
                mostrarMisAplicaciones()
                true
            }
            R.id.action_sign_out -> {
                signOut()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun mostrarMisAplicaciones() {
        if (userRol == "Candidato") {
            val intent = Intent(this, MisAplicacionesActivity::class.java)
            startActivity(intent)
        } else {
            Toast.makeText(this, "Esta opción está disponible solo para candidatos", Toast.LENGTH_LONG).show()
        }
    }

    private fun signOut() {
        auth.signOut()
        redirectToLogin()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}