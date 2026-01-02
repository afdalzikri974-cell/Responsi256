package com.kiki.tugasakhir

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*
import com.kiki.tugasakhir.utils.SessionManager
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var isExpense = true
    private val transactions = mutableListOf<Transaction>()
    private lateinit var adapter: TransactionAdapter
    private lateinit var sessionManager: SessionManager
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)
        database = FirebaseDatabase.getInstance().reference

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupButtons()
        setupDatePicker()
        setupCategoryDropdown()
        setupSaveButton()
        setupLogoutButton()

        loadTransactionsFromRealtimeDB()
    }

    private fun setupRecyclerView() {
        val rvTransactions = findViewById<RecyclerView>(R.id.rv_transactions)
        adapter = TransactionAdapter(transactions) { transactionToDelete ->
            transactions.remove(transactionToDelete)
            adapter.updateData(transactions)
            updateDashboard()
        }
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter
    }

    private fun setupButtons() {
        val btnIncome = findViewById<Button>(R.id.btn_pemasukan)
        val btnExpense = findViewById<Button>(R.id.btn_pengeluaran)
        updateButtonState(btnIncome, btnExpense)

        btnIncome.setOnClickListener {
            isExpense = false
            updateButtonState(btnIncome, btnExpense)
        }

        btnExpense.setOnClickListener {
            isExpense = true
            updateButtonState(btnIncome, btnExpense)
        }
    }

    private fun updateButtonState(btnIncome: Button, btnExpense: Button) {
        val colorActive = ContextCompat.getColor(
            this,
            if (isExpense) R.color.red_primary else R.color.green_primary
        )
        val colorInactive = ContextCompat.getColor(this, R.color.gray_bg)
        val textActive = ContextCompat.getColor(this, R.color.white)
        val textInactive = ContextCompat.getColor(this, R.color.text_secondary)

        if (isExpense) {
            btnExpense.setBackgroundColor(colorActive)
            btnExpense.setTextColor(textActive)
            btnIncome.setBackgroundColor(colorInactive)
            btnIncome.setTextColor(textInactive)
        } else {
            btnIncome.setBackgroundColor(colorActive)
            btnIncome.setTextColor(textActive)
            btnExpense.setBackgroundColor(colorInactive)
            btnExpense.setTextColor(textInactive)
        }
    }

    private fun setupDatePicker() {
        val etDate = findViewById<EditText>(R.id.et_date)
        val calendar = Calendar.getInstance()

        etDate.setText(
            "${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"
        )

        etDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d -> etDate.setText("$d/${m + 1}/$y") },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupCategoryDropdown() {
        val spinner = findViewById<Spinner>(R.id.spinner_category)
        val categories = listOf(
            "Pilih kategori",
            "Makan & Minum",
            "Transportasi",
            "Belanja",
            "Tagihan",
            "Hiburan",
            "Gaji",
            "Freelance",
            "Lainnya"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun setupSaveButton() {
        val btnSave = findViewById<Button>(R.id.btn_save)
        val etAmount = findViewById<EditText>(R.id.et_amount)
        val etDesc = findViewById<EditText>(R.id.et_description)
        val etDate = findViewById<EditText>(R.id.et_date)
        val spinner = findViewById<Spinner>(R.id.spinner_category)

        btnSave.setOnClickListener {
            val amountStr = etAmount.text.toString()
            val category = spinner.selectedItem.toString()

            if (amountStr.isEmpty() || category == "Pilih kategori") {
                Toast.makeText(this, "Lengkapi data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val transaction = Transaction(
                id = System.currentTimeMillis(),
                amount = amountStr.toLong(),
                category = category,
                date = etDate.text.toString(),
                description = etDesc.text.toString(),
                isExpense = isExpense
            )

            saveTransactionToRealtimeDB(transaction)

            etAmount.text.clear()
            etDesc.text.clear()
            spinner.setSelection(0)
        }
    }

    private fun saveTransactionToRealtimeDB(transaction: Transaction) {
        val userId = sessionManager.getUserId()
        if (userId == null) return

        val key = database.child("transactions").child(userId).push().key ?: return

        database.child("transactions")
            .child(userId)
            .child(key)
            .setValue(transaction)
    }

    private fun loadTransactionsFromRealtimeDB() {
        val userId = sessionManager.getUserId()
        if (userId == null) return

        database.child("transactions")
            .child(userId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    transactions.clear()

                    if (!snapshot.exists()) {
                        adapter.updateData(transactions)
                        updateDashboard()
                        return
                    }

                    for (data in snapshot.children) {
                        val trx = data.getValue(Transaction::class.java)
                        if (trx != null) transactions.add(trx)
                    }

                    transactions.sortByDescending { it.id }
                    adapter.updateData(transactions)
                    updateDashboard()
                }


                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@MainActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun setupLogoutButton() {
        findViewById<Button>(R.id.btn_logout).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { _, _ ->
                    sessionManager.logout()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun updateDashboard() {
        var totalIncome: Long = 0
        var totalExpense: Long = 0

        for (trx in transactions) {
            if (trx.isExpense) {
                totalExpense += trx.amount
            } else {
                totalIncome += trx.amount
            }
        }

        val totalBalance = totalIncome - totalExpense
        val formatRp = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        findViewById<TextView>(R.id.tv_balance_value).text = formatRp.format(totalBalance)
        findViewById<TextView>(R.id.tv_label_income).text = formatRp.format(totalIncome)
        findViewById<TextView>(R.id.tv_label_expense).text = formatRp.format(totalExpense)
        findViewById<TextView>(R.id.tv_transaction_count).text = "${transactions.size} transaksi"

        updateChart()
    }

    private fun updateChart() {
        val llChartContainer = findViewById<LinearLayout>(R.id.ll_chart_container)
        llChartContainer.removeAllViews()

        val expenseMap = mutableMapOf<String, Long>()
        var totalExpenseSum: Long = 0

        for (trx in transactions) {
            if (trx.isExpense) {
                val currentTotal = expenseMap.getOrDefault(trx.category, 0)
                expenseMap[trx.category] = currentTotal + trx.amount
                totalExpenseSum += trx.amount
            }
        }

        if (expenseMap.isEmpty()) {
            val tvEmpty = TextView(this)
            tvEmpty.text = "Belum ada data pengeluaran"
            tvEmpty.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tvEmpty.textSize = 12f
            llChartContainer.addView(tvEmpty)
            return
        }

        // Sort categories by amount descending
        val sortedCategories = expenseMap.toList().sortedByDescending { (_, value) -> value }.toMap()
        val formatNumber = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        formatNumber.maximumFractionDigits = 0

        for ((category, amount) in sortedCategories) {
            val view = LayoutInflater.from(this).inflate(R.layout.item_expense_category, llChartContainer, false)
            
            val tvCategoryName = view.findViewById<TextView>(R.id.tv_category_name)
            val tvCategoryAmount = view.findViewById<TextView>(R.id.tv_category_amount)
            val pbCategory = view.findViewById<ProgressBar>(R.id.pb_category)

            tvCategoryName.text = category
            tvCategoryAmount.text = formatNumber.format(amount)
            
            val percentage = if (totalExpenseSum > 0) (amount.toFloat() / totalExpenseSum.toFloat() * 100).toInt() else 0
            pbCategory.progress = percentage

            llChartContainer.addView(view)
        }
    }
}
