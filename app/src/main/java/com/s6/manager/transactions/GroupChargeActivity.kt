package com.s6.manager.transactions

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.s6.manager.databinding.ActivityGroupChargeBinding
import com.s6.manager.network.Repository
import com.s6.manager.util.PersianDateUtils
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * دو حالت کاملاً جدا از هم:
 *  1) شارژ گروهی بر اساس شارژ ثبت‌شده‌ی هر واحد (از بخش «ثبت واحد‌ها»).
 *  2) شارژ گروهی با یک مبلغ دلخواه یکسان برای همه‌ی واحدها.
 * هر دو، تشخیص مالک/مستاجر رو خودکار در بک‌اند انجام می‌دن.
 */
class GroupChargeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroupChargeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupChargeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.textDate.text = "تاریخ اجرا: ${PersianDateUtils.todayFormatted()}"

        binding.buttonRunPerUnitCharge.setOnClickListener { confirmAndRunPerUnit() }
        binding.buttonRunCustomCharge.setOnClickListener { confirmAndRunCustom() }
    }

    private fun nowIso() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date())

    // -------------------- بخش ۱: بر اساس شارژ ثبت‌شده‌ی هر واحد --------------------

    private fun confirmAndRunPerUnit() {
        AlertDialog.Builder(this)
            .setTitle("شارژ گروهی بر اساس شارژ هر واحد")
            .setMessage("برای همه‌ی واحدها، همون مبلغ شارژی که در «ثبت واحد‌ها» براشون تعریف شده، به‌عنوان بدهی جدید ثبت می‌شه. ادامه می‌دهید؟")
            .setPositiveButton("بله، اجرا کن") { _, _ -> runPerUnit() }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun runPerUnit() {
        binding.progressBarPerUnit.visibility = View.VISIBLE
        binding.buttonRunPerUnitCharge.isEnabled = false
        lifecycleScope.launch {
            Repository.groupChargePerUnit(nowIso())
                .onSuccess { map ->
                    binding.progressBarPerUnit.visibility = View.GONE
                    binding.buttonRunPerUnitCharge.isEnabled = true
                    val count = (map["createdCount"] as? Number)?.toInt() ?: 0
                    binding.textResultPerUnit.text = "برای $count واحد، بدهی شارژ (بر اساس شارژ خودشون) ثبت شد."
                    Toast.makeText(this@GroupChargeActivity, "انجام شد", Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    binding.progressBarPerUnit.visibility = View.GONE
                    binding.buttonRunPerUnitCharge.isEnabled = true
                    Toast.makeText(this@GroupChargeActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    // -------------------- بخش ۲: با مبلغ دلخواه --------------------

    private fun confirmAndRunCustom() {
        val amount = binding.editCustomAmount.text.toString().toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "مبلغ معتبر وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("شارژ گروهی با مبلغ دلخواه")
            .setMessage("مبلغ وارد شده برای همه‌ی واحدها (صرف‌نظر از شارژ ثبت‌شده‌شون) به‌عنوان بدهی جدید ثبت می‌شه. ادامه می‌دهید؟")
            .setPositiveButton("بله، اجرا کن") { _, _ -> runCustom(amount) }
            .setNegativeButton("انصراف", null)
            .show()
    }

    private fun runCustom(amount: Double) {
        binding.progressBarCustom.visibility = View.VISIBLE
        binding.buttonRunCustomCharge.isEnabled = false
        lifecycleScope.launch {
            Repository.groupChargeCustomAmount(nowIso(), amount)
                .onSuccess { map ->
                    binding.progressBarCustom.visibility = View.GONE
                    binding.buttonRunCustomCharge.isEnabled = true
                    val count = (map["createdCount"] as? Number)?.toInt() ?: 0
                    binding.textResultCustom.text = "برای $count واحد، بدهی به مبلغ دلخواه ثبت شد."
                    Toast.makeText(this@GroupChargeActivity, "انجام شد", Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    binding.progressBarCustom.visibility = View.GONE
                    binding.buttonRunCustomCharge.isEnabled = true
                    Toast.makeText(this@GroupChargeActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
