package com.kiki.tugasakhir

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private var transactions: MutableList<Transaction>,
    private val onDeleteClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDesc: TextView = view.findViewById(R.id.tv_desc)
        val tvCategory: TextView = view.findViewById(R.id.tv_category)
        val tvAmount: TextView = view.findViewById(R.id.tv_amount)
        val ivIcon: ImageView = view.findViewById(R.id.iv_icon)
        val btnDelete: ImageView = view.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = transactions[position]

        // Format angka Indonesia (titik ribuan, koma desimal)
        // Contoh: 7.000,00
        val numberFormat = NumberFormat.getNumberInstance(Locale("id", "ID"))
        numberFormat.minimumFractionDigits = 2
        numberFormat.maximumFractionDigits = 2
        val amountStr = numberFormat.format(item.amount)

        // Format mata uang untuk tampilan di sebelah kanan (Rp ...)
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val formattedAmount = currencyFormat.format(item.amount)

        holder.tvDesc.text = item.description
        
        // Keterangan: NamaKategori JumlahUang
        // Contoh: Makan & Minum 7.000,00
        holder.tvCategory.text = "${item.category} $amountStr"

        if (item.isExpense) {
            holder.tvAmount.text = "-$formattedAmount"
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.red_primary))
            holder.ivIcon.setImageResource(android.R.drawable.arrow_down_float)
            holder.ivIcon.setBackgroundResource(R.drawable.circle_bg_red)
            holder.ivIcon.setColorFilter(ContextCompat.getColor(holder.itemView.context, R.color.red_primary))
        } else {
            holder.tvAmount.text = "+$formattedAmount"
            holder.tvAmount.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.green_primary))
            holder.ivIcon.setImageResource(android.R.drawable.arrow_up_float)
            holder.ivIcon.setBackgroundResource(R.drawable.circle_bg_green)
            holder.ivIcon.setColorFilter(ContextCompat.getColor(holder.itemView.context, R.color.green_primary))
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount() = transactions.size

    fun updateData(newList: List<Transaction>) {
        transactions = newList.toMutableList()
        notifyDataSetChanged()
    }
}