package com.s6.manager.units

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.s6.manager.R
import com.s6.manager.databinding.ActivityUnitsBinding
import com.s6.manager.network.Repository
import com.s6.manager.network.UnitDto
import kotlinx.coroutines.launch

class UnitsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUnitsBinding
    private lateinit var adapter: UnitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUnitsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = UnitAdapter(
            onEdit = { showUnitDialog(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recyclerUnits.layoutManager = LinearLayoutManager(this)
        binding.recyclerUnits.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadUnits() }
        binding.fabAddUnit.setOnClickListener { showUnitDialog(null) }

        loadUnits()
    }

    private fun loadUnits() {
        binding.swipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            Repository.getUnits()
                .onSuccess {
                    adapter.submitList(it)
                    binding.swipeRefresh.isRefreshing = false
                }
                .onFailure {
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(this@UnitsActivity, "خطا در دریافت واحد‌ها: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun showUnitDialog(existing: UnitDto?) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_unit, null)
        val editUnitNumber = view.findViewById<EditText>(R.id.editUnitNumber)
        val editOwnerName = view.findViewById<EditText>(R.id.editOwnerName)
        val editOwnerPhone = view.findViewById<EditText>(R.id.editOwnerPhone)
        val checkHasTenant = view.findViewById<CheckBox>(R.id.checkHasTenant)
        val editTenantName = view.findViewById<EditText>(R.id.editTenantName)
        val editTenantPhone = view.findViewById<EditText>(R.id.editTenantPhone)
        val editCharge = view.findViewById<EditText>(R.id.editCharge)

        existing?.let {
            editUnitNumber.setText(it.unitNumber)
            editUnitNumber.isEnabled = false // شماره واحد کلید اصلی است، بعد از ساخت قابل تغییر نیست
            editOwnerName.setText(it.ownerName)
            editOwnerPhone.setText(it.ownerPhone)
            checkHasTenant.isChecked = it.hasTenant
            editTenantName.setText(it.tenantName)
            editTenantPhone.setText(it.tenantPhone)
            editCharge.setText(it.charge.toLong().toString())
        }

        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "ثبت واحد جدید" else "ویرایش واحد")
            .setView(view)
            .setPositiveButton("ذخیره") { _, _ ->
                val unitNumber = editUnitNumber.text.toString().trim()
                if (unitNumber.isEmpty()) {
                    Toast.makeText(this, "شماره واحد الزامی است", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val unit = UnitDto(
                    unitNumber = unitNumber,
                    ownerName = editOwnerName.text.toString().trim(),
                    ownerPhone = editOwnerPhone.text.toString().trim(),
                    tenantName = editTenantName.text.toString().trim(),
                    tenantPhone = editTenantPhone.text.toString().trim(),
                    hasTenant = checkHasTenant.isChecked,
                    charge = editCharge.text.toString().toDoubleOrNull() ?: 0.0
                )
                saveUnit(unit)
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun saveUnit(unit: UnitDto) {
        lifecycleScope.launch {
            Repository.addOrUpdateUnit(unit)
                .onSuccess {
                    Toast.makeText(this@UnitsActivity, "ذخیره شد", Toast.LENGTH_SHORT).show()
                    loadUnits()
                }
                .onFailure {
                    Toast.makeText(this@UnitsActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun confirmDelete(unit: UnitDto) {
        AlertDialog.Builder(this)
            .setTitle("حذف واحد ${unit.unitNumber}")
            .setMessage("مطمئنید؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    Repository.deleteUnit(unit.unitNumber)
                        .onSuccess { loadUnits() }
                        .onFailure { Toast.makeText(this@UnitsActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }
}
