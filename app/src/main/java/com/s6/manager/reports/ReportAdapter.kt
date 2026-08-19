package com.s6.manager.reports

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.s6.manager.databinding.ItemReportBinding
import com.s6.manager.network.TransactionDto
import com.s6.manager.util.MoneyUtils
import com.s6.manager.util.PersianDateUtils
import java.text.SimpleDateFormat
import java.util.Locale

class ReportAdapter(
    private val onMarkPaid: (TransactionDto) -> Unit
) : RecyclerView.Adapter<ReportAdapter.VH>() {

    private val items = mutableListOf<TransactionDto>()

    fun submitList(newItems: List<TransactionDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun currentList(): List<TransactionDto> = items

    inner class VH(val binding: ItemReportBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]
        val payerLabel = if (t.payerType == "Owner") "مالک" else "مستاجر"
        val typeLabel = when (t.type) {
            "Debt" -> "بدهی"
            "Deposit" -> "واریزی"
            else -> "تعمیرات بلوک"
        }
        holder.binding.textReportTitle.text = "واحد ${t.unitNumber} — $payerLabel — $typeLabel"
        holder.binding.textReportDesc.text = "${t.description} — ${formatDate(t.dateISO)}"
        holder.binding.textReportAmount.text = MoneyUtils.formatToman(t.amount.toLong())

        val color = when (t.type) {
            "Debt" -> android.graphics.Color.parseColor("#E74C3C")
            "Deposit" -> android.graphics.Color.parseColor("#2ECC71")
            else -> android.graphics.Color.parseColor("#F1C40F")
        }
        holder.binding.colorBar.setBackgroundColor(color)

        if (t.type == "Debt") {
            if (t.status == "Paid") {
                holder.binding.textReportStatus.visibility = android.view.View.VISIBLE
                holder.binding.textReportStatus.text = "پرداخت شد"
                holder.binding.buttonMarkPaid.visibility = android.view.View.GONE
            } else {
                holder.binding.textReportStatus.visibility = android.view.View.GONE
                holder.binding.buttonMarkPaid.visibility = android.view.View.VISIBLE
                holder.binding.buttonMarkPaid.setOnClickListener { onMarkPaid(t) }
            }
        } else {
            holder.binding.textReportStatus.visibility = android.view.View.GONE
            holder.binding.buttonMarkPaid.visibility = android.view.View.GONE
        }
    }

    override fun getItemCount() = items.size

    private fun formatDate(iso: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val date = sdf.parse(iso) ?: return iso
            PersianDateUtils.formatDate(date)
        } catch (e: Exception) {
            iso
        }
    }
}
