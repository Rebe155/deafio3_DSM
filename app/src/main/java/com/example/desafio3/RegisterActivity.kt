package com.example.desafio3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.desafio3.data.RealtimeDatabaseService
import com.example.desafio3.data.Usuario

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etNombre: TextInputEditText
    private lateinit var etApellido: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var rgRol: RadioGroup
    private lateinit var etAnosExperiencia: TextInputEditText
    private lateinit var etTituloAcademico: TextInputEditText
    private lateinit var btnRegister: Button
    private lateinit var btnLogin: Button
    private var isRegistering = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()
        initViews()
        setupClickListeners()
        prefillEmail()
    }

    private fun initViews() {
        etNombre = findViewById(R.id.etNombre)
        etApellido = findViewById(R.id.etApellido)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        rgRol = findViewById(R.id.rgRol)
        etAnosExperiencia = findViewById(R.id.etAnosExperiencia)
        etTituloAcademico = findViewById(R.id.etTituloAcademico)
        btnRegister = findViewById(R.id.btnRegister)
        btnLogin = findViewById(R.id.btnLogin)
    }

    private fun setupClickListeners() {
        btnRegister.setOnClickListener {
            if (isRegistering) return@setOnClickListener

            val nombre = etNombre.text.toString().trim()
            val apellido = etApellido.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val selectedRolId = rgRol.checkedRadioButtonId
            val anosExperiencia = etAnosExperiencia.text.toString().trim()
            val tituloAcademico = etTituloAcademico.text.toString().trim()

            if (validateInputs(nombre, apellido, email, password, selectedRolId, anosExperiencia, tituloAcademico)) {
                val rol = findViewById<RadioButton>(selectedRolId).text.toString()
                isRegistering = true
                btnRegister.isEnabled = false
                registerUser(nombre, apellido, email, password, rol, anosExperiencia.toInt(), tituloAcademico)
            }
        }

        btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun prefillEmail() {
        val emailFromIntent = intent.getStringExtra("EMAIL")
        if (!emailFromIntent.isNullOrEmpty()) {
            etEmail.setText(emailFromIntent)
        }
    }

    private fun validateInputs(
        nombre: String, apellido: String, email: String, password: String,
        selectedRolId: Int, anosExperiencia: String, tituloAcademico: String
    ): Boolean {
        if (nombre.isEmpty()) {
            etNombre.error = "El nombre es requerido"
            return false
        }
        if (apellido.isEmpty()) {
            etApellido.error = "El apellido es requerido"
            return false
        }
        if (email.isEmpty()) {
            etEmail.error = "El correo electrónico es requerido"
            return false
        }
        if (password.isEmpty()) {
            etPassword.error = "La contraseña es requerida"
            return false
        }
        if (password.length < 6) {
            etPassword.error = "La contraseña debe tener al menos 6 caracteres"
            return false
        }
        if (selectedRolId == -1) {
            Toast.makeText(this, "Seleccione un rol", Toast.LENGTH_SHORT).show()
            return false
        }
        if (anosExperiencia.isEmpty()) {
            etAnosExperiencia.error = "Los años de experiencia son requeridos"
            return false
        }
        if (tituloAcademico.isEmpty()) {
            etTituloAcademico.error = "El título académico es requerido"
            return false
        }
        return true
    }

    private fun registerUser(
        nombre: String, apellido: String, email: String, password: String,
        rol: String, anosExperiencia: Int, tituloAcademico: String
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val usuarioExistente = RealtimeDatabaseService.obtenerUsuarioPorEmail(email)
                if (usuarioExistente != null) {
                    runOnUiThread {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Este correo ya está registrado",
                            Toast.LENGTH_LONG
                        ).show()
                        resetRegisterButton()
                    }
                    return@launch
                }

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            if (user != null) {
                                val profileUpdates = UserProfileChangeRequest.Builder()
                                    .setDisplayName("$nombre $apellido")
                                    .build()

                                user.updateProfile(profileUpdates)
                                    .addOnCompleteListener { profileTask ->
                                        if (profileTask.isSuccessful) {
                                            CoroutineScope(Dispatchers.IO).launch {
                                                val usuario = Usuario(
                                                    firebaseUid = user.uid,
                                                    nombre = nombre,
                                                    apellido = apellido,
                                                    correo = email,
                                                    rol = rol,
                                                    anosExperiencia = anosExperiencia,
                                                    tituloAcademico = tituloAcademico
                                                )

                                                try {
                                                    val exito = RealtimeDatabaseService.guardarUsuario(usuario)
                                                    runOnUiThread {
                                                        if (exito) {
                                                            Toast.makeText(
                                                                this@RegisterActivity,
                                                                "Registro exitoso",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                            val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                                                            startActivity(intent)
                                                            finish()
                                                        } else {
                                                            Toast.makeText(
                                                                this@RegisterActivity,
                                                                "Error al guardar usuario",
                                                                Toast.LENGTH_LONG
                                                            ).show()
                                                            resetRegisterButton()
                                                        }
                                                    }
                                                } catch (e: Exception) {
                                                    runOnUiThread {
                                                        Toast.makeText(
                                                            this@RegisterActivity,
                                                            "Error: ${e.message}",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                        resetRegisterButton()
                                                    }
                                                }
                                            }
                                        } else {
                                            Toast.makeText(
                                                this@RegisterActivity,
                                                "Error al actualizar perfil: ${profileTask.exception?.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            resetRegisterButton()
                                        }
                                    }
                            }
                        } else {
                            Toast.makeText(
                                this@RegisterActivity,
                                "Error en el registro: ${task.exception?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                            resetRegisterButton()
                        }
                    }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    resetRegisterButton()
                }
            }
        }
    }

    private fun resetRegisterButton() {
        isRegistering = false
        btnRegister.isEnabled = true
    }
}