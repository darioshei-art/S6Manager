package com.s6.manager.units

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.s6.manager.network.UnitDto
import com.s6.manager.databinding.ItemUnitBinding
import com.s6.manager.util.MoneyUtils

class UnitAdapter(
    private val onEdit: (UnitDto) -> Unit,
    private val onDelete: (UnitDto) -> Unit
) : RecyclerView.Adapter<UnitAdapter.VH>() {

    private val items = mutableListOf<UnitDto>()

    fun submitList(newItems: List<UnitDto>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemUnitBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemUnitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]
        holder.binding.textUnitTitle.text = "واحد ${u.unitNumber}"
        holder.binding.textUnitOwner.text = "مالک: ${u.ownerName} — ${u.ownerPhone}"
        holder.binding.textUnitTenant.text = if (u.hasTenant) "مستاجر: ${u.tenantName} — ${u.tenantPhone}" else "بدون مستاجر"
        holder.binding.textUnitCharge.text = "شارژ: ${MoneyUtils.formatToman(u.charge.toLong())}"
        holder.binding.buttonEditUnit.setOnClickListener { onEdit(u) }
        holder.binding.buttonDeleteUnit.setOnClickListener { onDelete(u) }
    }

    override fun getItemCount() = items.size
}
