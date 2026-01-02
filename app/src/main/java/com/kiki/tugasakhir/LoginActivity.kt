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
import com.kiki.tugasakhir.utils.SessionManager
import com.kiki.tugasakhir.utils.ValidationUtils
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvSignup: TextView
    private lateinit var tvForgotPassword: TextView

    private lateinit var sessionManager: SessionManager
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)
        database = AppDatabase.getDatabase(this)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.et_login_email)
        etPassword = findViewById(R.id.et_login_password)
        btnLogin = findViewById(R.id.btn_login)
        tvSignup = findViewById(R.id.tv_signup)
        tvForgotPassword = findViewById(R.id.tv_forgot_password)
    }

    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            handleLogin()
        }

        tvSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Fitur akan segera hadir", Toast.LENGTH_SHORT).show()
        }

        tvForgotPassword.setOnClickListener {
            // Arahkan ke halaman Lupa Password
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun handleLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()

        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            return
        }

        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.error = "Format email tidak valid"
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            return
        }

        lifecycleScope.launch {
            val user = database.userDao().login(email, password)

            if (user != null) {
                sessionManager.createLoginSession(user.id, user.username)
                Toast.makeText(this@LoginActivity, "Login berhasil!", Toast.LENGTH_SHORT).show()

                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this@LoginActivity, "Email atau password salah", Toast.LENGTH_SHORT).show()
            }
        }
    }
}