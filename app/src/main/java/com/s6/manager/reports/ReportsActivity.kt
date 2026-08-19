package com.s6.manager.reports

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.s6.manager.databinding.ActivityReportsBinding
import com.s6.manager.network.Repository
import com.s6.manager.network.TransactionDto
import com.s6.manager.util.MoneyUtils
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportsBinding
    private lateinit var adapter: ReportAdapter

    private val typeOptions = listOf("همه انواع" to null, "بدهی" to "Debt", "واریزی" to "Deposit", "تعمیرات بلوک" to "Repair")
    private val payerOptions = listOf("مالک یا مستاجر" to null, "مالک" to "Owner", "مستاجر" to "Tenant")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = ReportAdapter(onMarkPaid = { markPaid(it) })
        binding.recyclerReport.layoutManager = LinearLayoutManager(this)
        binding.recyclerReport.adapter = adapter

        binding.spinnerType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, typeOptions.map { it.first })
        binding.spinnerPayer.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, payerOptions.map { it.first })

        binding.buttonApplyFilters.setOnClickListener { loadReport() }
        binding.editSearch.setOnEditorActionListener { _, _, _ -> loadReport(); true }

        binding.buttonExportPdf.setOnClickListener { exportPdf() }
        binding.buttonExportJpeg.setOnClickListener { exportJpeg() }

        loadReport()
    }

    private fun loadReport() {
        val type = typeOptions[binding.spinnerType.selectedItemPosition].second
        val payer = payerOptions[binding.spinnerPayer.selectedItemPosition].second
        val unit = binding.editFilterUnit.text.toString().trim().ifEmpty { null }
        val search = binding.editSearch.text.toString().trim().ifEmpty { null }

        lifecycleScope.launch {
            Repository.getReport(unitNumber = unit, payerType = payer, type = type, search = search)
                .onSuccess { adapter.submitList(it) }
                .onFailure { Toast.makeText(this@ReportsActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }

    private fun markPaid(tx: TransactionDto) {
        AlertDialog.Builder(this)
            .setTitle("علامت‌گذاری به‌عنوان پرداخت‌شده")
            .setMessage("بدهی واحد ${tx.unitNumber} به مبلغ ${MoneyUtils.formatToman(tx.amount.toLong())} پرداخت شده؟")
            .setPositiveButton("بله، پرداخت شد") { _, _ ->
                lifecycleScope.launch {
                    Repository.markDebtPaid(tx.id)
                        .onSuccess {
                            Toast.makeText(this@ReportsActivity, "به‌روزرسانی شد", Toast.LENGTH_SHORT).show()
                            loadReport()
                        }
                        .onFailure { Toast.makeText(this@ReportsActivity, "خطا: ${it.message}", Toast.LENGTH_LONG).show() }
                }
            }
            .setNegativeButton("انصراف", null)
            .show()
    }

    // -------------------------------------------------------------------
    // Export: renders the current filtered list into a table bitmap first,
    // then either saves it as JPEG directly, or wraps it inside a PDF page.
    // -------------------------------------------------------------------

    private fun renderTableBitmap(): Bitmap {
        val list = adapter.currentList()
        val rowHeight = 90
        val headerHeight = 100
        val width = 1000
        val height = headerHeight + rowHeight * (list.size + 1)

        val bitmap = Bitmap.createBitmap(width, maxOf(height, 300), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#0A1A33"))

        val paintHeader = android.text.TextPaint().apply {
            color = Color.parseColor("#D4AF37")
            textSize = 34f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val paintText = android.text.TextPaint().apply {
            color = Color.WHITE
            textSize = 28f
            isAntiAlias = true
        }

        drawRtlText(canvas, "گزارش بلوک S6", width - 30, 20, paintHeader)

        var y = headerHeight + 10
        for (t in list) {
            val rowColor = when (t.type) {
                "Debt" -> Color.parseColor("#3A1A1A")
                "Deposit" -> Color.parseColor("#1A3A22")
                else -> Color.parseColor("#3A351A")
            }
            canvas.drawRect(10f, y.toFloat(), (width - 10).toFloat(), (y + rowHeight - 15).toFloat(), android.graphics.Paint().apply { color = rowColor })

            val payerLabel = if (t.payerType == "Owner") "مالک" else "مستاجر"
            val typeLabel = when (t.type) { "Debt" -> "بدهی"; "Deposit" -> "واریزی"; else -> "تعمیرات" }
            val statusLabel = if (t.type == "Debt") (if (t.status == "Paid") " (پرداخت شد)" else " (پرداخت‌نشده)") else ""
            val line = "واحد ${t.unitNumber} | $payerLabel | $typeLabel$statusLabel | ${MoneyUtils.formatToman(t.amount.toLong())}"
            drawRtlText(canvas, line, width - 30, y + 25, paintText)
            y += rowHeight
        }

        return bitmap
    }

    /** Draws Persian/RTL text properly right-aligned at (rightX, topY) using StaticLayout. */
    private fun drawRtlText(canvas: Canvas, text: String, rightX: Int, topY: Int, paint: android.text.TextPaint) {
        val layoutWidth = rightX
        val layout = android.text.StaticLayout.Builder
            .obtain(text, 0, text.length, paint, layoutWidth)
            .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(android.text.TextDirectionHeuristics.RTL)
            .build()
        canvas.save()
        canvas.translate(0f, topY.toFloat())
        layout.draw(canvas)
        canvas.restore()
    }

    private fun exportJpeg() {
        try {
            val bitmap = renderTableBitmap()
            val dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val file = File(dir, "گزارش_S6_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out) }
            Toast.makeText(this, "ذخیره شد: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "خطا در خروجی JPEG: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun exportPdf() {
        try {
            val bitmap = renderTableBitmap()
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawBitmap(bitmap, 0f, 0f, null)
            document.finishPage(page)

            val dir = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val file = File(dir, "گزارش_S6_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()
            Toast.makeText(this, "ذخیره شد: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "خطا در خروجی PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
