package com.kiki.tugasakhir.utils

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return email.contains("@") && email.contains(".")
    }

    fun isValidPassword(password: String): Boolean {
        if (password.length < 6) return false

        val hasUpperCase = password.any { it.isUpperCase() }
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        return hasUpperCase && hasLowerCase && hasDigit && hasSymbol
    }

    fun getPasswordErrorMessage(password: String): String {
        val errors = mutableListOf<String>()

        if (password.length < 6) errors.add("minimal 6 karakter")
        if (!password.any { it.isUpperCase() }) errors.add("huruf besar")
        if (!password.any { it.isLowerCase() }) errors.add("huruf kecil")
        if (!password.any { it.isDigit() }) errors.add("angka")
        if (!password.any { !it.isLetterOrDigit() }) errors.add("simbol")

        return "Password harus mengandung: ${errors.joinToString(", ")}"
    }
}