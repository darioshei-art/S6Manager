package com.s6.manager.transactions

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.s6.manager.R
import com.s6.manager.databinding.ActivityDebtDepositBinding
import com.s6.manager.network.Repository
import com.s6.manager.network.TransactionWriteDto
import com.s6.manager.util.PersianDateUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DebtDepositActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDebtDepositBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDebtDepositBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.textDate.text = "تاریخ ثبت: ${PersianDateUtils.todayFormatted()}"

        binding.buttonSubmit.setOnClickListener { submit() }
    }

    private fun submit() {
        val type = when (binding.radioGroupType.checkedRadioButtonId) {
            R.id.radioDebt -> "Debt"
            R.id.radioDeposit -> "Deposit"
            else -> "Repair"
        }
        val payerType = when (binding.radioGroupPayer.checkedRadioButtonId) {
            R.id.radioOwner -> "Owner"
            else -> "Tenant"
        }
        val unitNumber = binding.editUnitNumber.text.toString().trim()
        val amount = binding.editAmount.text.toString().toDoubleOrNull()
        val description = binding.editDescription.text.toString().trim()

        if (type != "Repair" && unitNumber.isEmpty()) {
            Toast.makeText(this, "شماره واحد را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "مبلغ معتبر وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }

        val isoDate = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())

        val tx = TransactionWriteDto(
            dateISO = isoDate,
            unitNumber = if (type == "Repair") "-" else unitNumber,
            payerType = payerType,
            type = type,
            amount = amount,
            description = description
        )

        lifecycleScope.launch {
            Repository.addTransaction(tx)
                .onSuccess {
                    Toast.makeText(this@DebtDepositActivity, "با موفقیت ثبت شد", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .onFailure {
                    Toast.makeText(this@DebtDepositActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
