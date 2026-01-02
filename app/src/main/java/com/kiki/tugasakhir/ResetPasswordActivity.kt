package com.kiki.tugasakhir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView // Tambahkan import ini
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.kiki.tugasakhir.database.AppDatabase
import kotlinx.coroutines.launch

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var etNewPass: EditText
    private lateinit var etConfirmPass: EditText
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView // 1. TARUH DI SINI
    private lateinit var database: AppDatabase
    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        database = AppDatabase.getDatabase(this)
        email = intent.getStringExtra("EMAIL")

        etNewPass = findViewById(R.id.et_new_password)
        etConfirmPass = findViewById(R.id.et_confirm_password)
        btnSave = findViewById(R.id.btn_save_password)
        btnBack = findViewById(R.id.btn_back_reset) // 2. TARUH DI SINI

        // 3. TARUH LOGIKA KLIK DI SINI
        btnBack.setOnClickListener {
            onBackPressed()
        }

        btnSave.setOnClickListener {
            handleResetPassword()
        }
    }

    private fun handleResetPassword() {
        val newPass = etNewPass.text.toString()
        val confirmPass = etConfirmPass.text.toString()

        if (newPass.isEmpty() || confirmPass.isEmpty()) {
            Toast.makeText(this, "Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPass != confirmPass) {
            etConfirmPass.error = "Password tidak cocok"
            return
        }

        lifecycleScope.launch {
            email?.let {
                database.userDao().updatePassword(it, newPass)
                Toast.makeText(this@ResetPasswordActivity, "Password berhasil diperbarui!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this@ResetPasswordActivity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}