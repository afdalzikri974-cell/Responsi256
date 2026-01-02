package com.kiki.tugasakhir

data class Transaction(
    var id: Long = 0L,
    var amount: Long = 0L,
    var category: String = "",
    var date: String = "",
    var description: String = "",
    var isExpense: Boolean = true
)
