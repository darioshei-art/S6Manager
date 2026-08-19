package com.s6.manager.plans

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.s6.manager.R
import com.s6.manager.databinding.ActivityFuturePlansBinding
import com.s6.manager.network.FuturePlanWriteDto
import com.s6.manager.network.Repository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FuturePlansActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFuturePlansBinding
    private lateinit var adapter: PlanAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFuturePlansBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = PlanAdapter(onDelete = { confirmDelete(it) })
        binding.recyclerPlans.layoutManager = LinearLayoutManager(this)
        binding.recyclerPlans.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadPlans() }
        binding.fabAddPlan.setOnClickListener { showAddDialog() }

        loadPlans()
    }

    private fun loadPlans() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            Repository.getFuturePlans()
                .onSuccess {
                    adapter.submitList(it)
                    binding.swipeRefresh.isRefreshing = false
                }
                .onFailure {
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(this@FuturePlansActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun showAddDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_plan, null)
        val editTitle = view.findViewById<EditText>(R.id.editPlanTitle)
        val editAmount = view.findViewById<EditText>(R.id.editPlanAmount)
        val editDesc = view.findViewById<EditText>(R.id.editPlanDescription)

        AlertDialog.Builder(this)
            .setTitle("ثبت برنامه‌ی آینده")
            .setView(view)
            .setPositiveButton("ذخیره") { _, _ ->
                val title = editTitle.text.toString().trim()
                val amount = editAmount.text.toString().toDoubleOrNull() ?: 0.0
                val desc = editDesc.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "عنوان الزامی است", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val isoDate = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())
                val plan = FuturePlanWriteDto(title = title, amount = amount, dateISO = isoDate, description = desc)
                lifecycleScope.launch {
                    Repository.addFuturePlan(plan)
                        .onSuccess { loadPlans() }
                        .onFailure { Toast.makeText(this@FuturePlansActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun confirmDelete(plan: com.s6.manager.network.FuturePlanDto) {
        AlertDialog.Builder(this)
            .setTitle("حذف برنامه")
            .setMessage("«${plan.title}» حذف شود؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    Repository.deleteFuturePlan(plan.id)
                        .onSuccess { loadPlans() }
                        .onFailure { Toast.makeText(this@FuturePlansActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }
}
