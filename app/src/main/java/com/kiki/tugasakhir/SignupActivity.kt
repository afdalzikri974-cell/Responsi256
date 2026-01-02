package com.kiki.tugasakhir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kiki.tugasakhir.database.AppDatabase
import com.kiki.tugasakhir.database.User
import com.kiki.tugasakhir.utils.SessionManager
import com.kiki.tugasakhir.utils.ValidationUtils
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnSignup: Button
    private lateinit var tvLogin: TextView

    private lateinit var sessionManager: SessionManager
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        sessionManager = SessionManager(this)
        database = AppDatabase.getDatabase(this)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.et_signup_email)
        etUsername = findViewById(R.id.et_signup_username)
        etPassword = findViewById(R.id.et_signup_password)
        etConfirmPassword = findViewById(R.id.et_signup_confirm_password)
        btnSignup = findViewById(R.id.btn_signup)
        tvLogin = findViewById(R.id.tv_login)
    }

    private fun setupClickListeners() {
        btnSignup.setOnClickListener {
            handleSignup()
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun handleSignup() {
        val email = etEmail.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            return
        }

        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.error = "Format email tidak valid"
            return
        }

        if (username.isEmpty()) {
            etUsername.error = "Username tidak boleh kosong"
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            return
        }

        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.error = ValidationUtils.getPasswordErrorMessage(password)
            return
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Konfirmasi password tidak boleh kosong"
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Password tidak cocok"
            return
        }

        lifecycleScope.launch {
            val existingEmail = database.userDao().getUserByEmail(email)
            if (existingEmail != null) {
                Toast.makeText(this@SignupActivity, "Email sudah terdaftar", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val existingUsername = database.userDao().getUserByUsername(username)
            if (existingUsername != null) {
                Toast.makeText(this@SignupActivity, "Username sudah digunakan", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val newUser = User(
                email = email,
                username = username,
                password = password
            )

            val userId = database.userDao().insertUser(newUser)

            if (userId > 0) {
                sessionManager.createLoginSession(userId.toInt(), username)
                Toast.makeText(this@SignupActivity, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()

                startActivity(Intent(this@SignupActivity, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this@SignupActivity, "Registrasi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }
}