package com.s6.manager.plans

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.s6.manager.databinding.ItemPlanBinding
import com.s6.manager.network.FuturePlanDto
import com.s6.manager.util.MoneyUtils

class PlanAdapter(
    private val onDelete: (FuturePlanDto) -> Unit
) : RecyclerView.Adapter<PlanAdapter.VH>() {

    private val items = mutableListOf<FuturePlanDto>()

    fun submitList(newItems: List<FuturePlanDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemPlanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPlanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.binding.textPlanTitle.text = p.title
        holder.binding.textPlanDesc.text = p.description
        holder.binding.textPlanAmount.text = "هزینه‌ی برآوردی: ${MoneyUtils.formatToman(p.amount.toLong())}"
        holder.binding.buttonDeletePlan.setOnClickListener { onDelete(p) }
    }

    override fun getItemCount() = items.size
}
