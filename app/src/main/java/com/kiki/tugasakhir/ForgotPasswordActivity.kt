package com.kiki.tugasakhir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnSendOtp: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        etEmail = findViewById(R.id.et_email_forgot)
        btnSendOtp = findViewById(R.id.btn_send_otp)
        btnBack = findViewById(R.id.btn_back)

        btnBack.setOnClickListener { finish() }

        btnSendOtp.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                etEmail.error = "Email harus diisi"
                return@setOnClickListener
            }

            // SIMULASI GENERATE OTP (4 Digit)
            val otpCode = (1000..9999).random().toString()

            // Di aplikasi nyata, di sini Anda memanggil API untuk kirim email.
            // Untuk demo, kita tampilkan OTP di Toast agar bisa dicoba.
            Toast.makeText(this, "Kode OTP Anda: $otpCode", Toast.LENGTH_LONG).show()

            // Pindah ke halaman Verifikasi OTP membawa data email dan kode OTP
            val intent = Intent(this, OtpVerificationActivity::class.java)
            intent.putExtra("EMAIL", email)
            intent.putExtra("OTP_CODE", otpCode)
            startActivity(intent)
        }
    }
}