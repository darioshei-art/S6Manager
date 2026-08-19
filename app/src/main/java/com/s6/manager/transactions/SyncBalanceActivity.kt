package com.s6.manager.transactions

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.s6.manager.databinding.ActivitySyncBalanceBinding
import com.s6.manager.network.Repository
import com.s6.manager.util.MoneyUtils
import kotlinx.coroutines.launch

class SyncBalanceActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySyncBalanceBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySyncBalanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        loadBalance()

        binding.buttonSync.setOnClickListener { syncBalance() }
    }

    private fun loadBalance() {
        lifecycleScope.launch {
            Repository.getBalance()
                .onSuccess { binding.textCurrentBalance.text = MoneyUtils.formatToman(it.balance.toLong()) }
                .onFailure { Toast.makeText(this@SyncBalanceActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }

    private fun syncBalance() {
        val newBalance = binding.editNewBalance.text.toString().toDoubleOrNull()
        if (newBalance == null) {
            Toast.makeText(this, "مبلغ معتبر وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            Repository.syncBalance(newBalance)
                .onSuccess {
                    Toast.makeText(this@SyncBalanceActivity, "موجودی صندوق به‌روزرسانی شد", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .onFailure { Toast.makeText(this@SyncBalanceActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }
}
