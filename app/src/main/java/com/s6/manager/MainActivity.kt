package com.s6.manager

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.android.material.navigation.NavigationView
import com.s6.manager.databinding.ActivityMainBinding
import com.s6.manager.network.Repository
import com.s6.manager.network.TransactionDto
import com.s6.manager.plans.FuturePlansActivity
import com.s6.manager.reports.ReportsActivity
import com.s6.manager.transactions.DebtDepositActivity
import com.s6.manager.transactions.GroupChargeActivity
import com.s6.manager.transactions.SyncBalanceActivity
import com.s6.manager.units.UnitsActivity
import com.s6.manager.util.MoneyUtils
import com.s6.manager.util.PersianDateUtils
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.END)
        }

        binding.textDate.text = PersianDateUtils.todayFormatted()

        binding.buttonDownloadDepositsChart.setOnClickListener {
            saveChartAsImage(binding.chartDeposits, "واریزی_ها")
        }
        binding.buttonDownloadDebtsChart.setOnClickListener {
            saveChartAsImage(binding.chartDebts, "بدهی_ها")
        }

        binding.navView.setNavigationItemSelectedListener(navListener)

        loadDashboardData()
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData() // هر بار که از یکی از صفحات برمی‌گردیم، داشبورد رو تازه می‌کنیم
    }

    private fun loadDashboardData() {
        lifecycleScope.launch {
            Repository.getBalance().onSuccess {
                binding.textFundBalance.text = MoneyUtils.formatToman(it.balance.toLong())
            }
        }
        lifecycleScope.launch {
            Repository.getReport().onSuccess { list -> renderChartsFromReport(list) }
        }
    }

    private fun renderChartsFromReport(list: List<TransactionDto>) {
        // نمودار واریزی‌ها به تفکیک واحد
        val depositsByUnit = list.filter { it.type == "Deposit" }
            .groupBy { it.unitNumber }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val depositEntries = depositsByUnit.map { (unit, amount) -> PieEntry(amount.toFloat(), "واحد $unit") }
        if (depositEntries.isNotEmpty()) {
            styleAndSet(binding.chartDeposits, depositEntries, defaultGoldPalette(depositEntries.size))
        }

        // نمودار بدهی‌ها به تفکیک مالک/مستاجر (فقط بدهی‌های پرداخت‌نشده)
        val pendingDebts = list.filter { it.type == "Debt" && it.status == "Pending" }
        val ownerDebt = pendingDebts.filter { it.payerType == "Owner" }.sumOf { it.amount }
        val tenantDebt = pendingDebts.filter { it.payerType == "Tenant" }.sumOf { it.amount }
        val debtEntries = mutableListOf<PieEntry>()
        if (ownerDebt > 0) debtEntries.add(PieEntry(ownerDebt.toFloat(), "بدهی مالک"))
        if (tenantDebt > 0) debtEntries.add(PieEntry(tenantDebt.toFloat(), "بدهی مستاجر"))
        if (debtEntries.isNotEmpty()) {
            styleAndSet(binding.chartDebts, debtEntries, intArrayOf(
                Color.parseColor("#E74C3C"), Color.parseColor("#C0392B")
            ))
        }
    }

    private fun defaultGoldPalette(count: Int): IntArray {
        val base = listOf("#D4AF37", "#F1D888", "#8C6E1F", "#B8962E", "#E8CE7A", "#6E551A")
        return IntArray(count) { Color.parseColor(base[it % base.size]) }
    }

    private fun styleAndSet(chart: PieChart, entries: List<PieEntry>, colors: IntArray) {
        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors.toList()
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 12f

        chart.data = PieData(dataSet)
        chart.description.isEnabled = false
        chart.legend.textColor = Color.WHITE
        chart.setEntryLabelColor(Color.WHITE)
        chart.setHoleColor(Color.TRANSPARENT)
        chart.animateY(800)
        chart.invalidate()
    }

    private fun saveChartAsImage(chart: PieChart, baseName: String) {
        try {
            val bitmap: Bitmap = chart.chartBitmap
            val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val file = File(dir, "$baseName.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            android.widget.Toast.makeText(this, "نمودار ذخیره شد: ${file.absolutePath}", android.widget.Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "خطا در دانلود نمودار", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private val navListener = NavigationView.OnNavigationItemSelectedListener { item ->
        binding.drawerLayout.closeDrawer(GravityCompat.END)
        when (item.itemId) {
            R.id.nav_units -> { startActivity(Intent(this, UnitsActivity::class.java)); true }
            R.id.nav_debt_deposit -> { startActivity(Intent(this, DebtDepositActivity::class.java)); true }
            R.id.nav_group_charge -> { startActivity(Intent(this, GroupChargeActivity::class.java)); true }
            R.id.nav_sync_balance -> { startActivity(Intent(this, SyncBalanceActivity::class.java)); true }
            R.id.nav_reports -> { startActivity(Intent(this, ReportsActivity::class.java)); true }
            R.id.nav_future_plans -> { startActivity(Intent(this, FuturePlansActivity::class.java)); true }
            R.id.nav_logout -> { performSecureLogout(); true }
            else -> false
        }
    }
}
