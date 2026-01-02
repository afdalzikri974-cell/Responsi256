package com.kiki.tugasakhir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kiki.tugasakhir.R
import com.kiki.tugasakhir.ResetPasswordActivity

class OtpVerificationActivity : AppCompatActivity() {

    private lateinit var etOtp: EditText
    private lateinit var btnVerify: Button
    private lateinit var tvEmailInfo: TextView
    private lateinit var btnBack: ImageView

    private var generatedOtp: String? = null
    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        etOtp = findViewById(R.id.et_otp_input)
        btnVerify = findViewById(R.id.btn_verify)
        tvEmailInfo = findViewById(R.id.tv_email_sent)
        btnBack = findViewById(R.id.btn_back_otp)

        btnBack.setOnClickListener {
            onBackPressed()
        }

        generatedOtp = intent.getStringExtra("OTP_CODE")
        email = intent.getStringExtra("EMAIL")

        tvEmailInfo.text = "Kode 4 digit telah dikirim ke $email"

        btnVerify.setOnClickListener {
            val inputOtp = etOtp.text.toString()

            if (inputOtp.isEmpty()) {
                etOtp.error = "Masukkan kode OTP"
                return@setOnClickListener
            }

            // --- PERUBAHAN DI SINI ---
            if (inputOtp == generatedOtp) {
                Toast.makeText(this, "Verifikasi Berhasil!", Toast.LENGTH_SHORT).show()

                // Pindah ke ResetPasswordActivity
                val intent = Intent(this, ResetPasswordActivity::class.java)
                intent.putExtra("EMAIL", email) // Kirim email agar ResetPasswordActivity tahu siapa yang diupdate
                startActivity(intent)

                finish() // Menutup halaman OTP agar tidak bisa kembali ke sini lagi
            } else {
                etOtp.error = "Kode OTP salah"
                Toast.makeText(this, "Kode OTP tidak sesuai", Toast.LENGTH_SHORT).show()
            }
            // --------------------------
        }
    }
}