package com.ksheerasagara.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.ksheerasagara.app.data.entity.Cow
import com.ksheerasagara.app.data.entity.Expense
import com.ksheerasagara.app.data.entity.MilkEntry
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfMaker {

    private fun openPdf(
        ctx: Context,
        file: File
    ) {

        val uri = FileProvider.getUriForFile(
            ctx,
            ctx.packageName + ".fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {

            setDataAndType(
                uri,
                "application/pdf"
            )

            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        ctx.startActivity(intent)
    }

    private fun out(
        ctx: Context,
        name: String
    ): File {

        val dir = File(
            ctx.filesDir,
            "pdfs"
        ).apply {
            mkdirs()
        }

        return File(dir, name)
    }

    // ─────────────────────────────
    // Milk Slip PDF
    // ─────────────────────────────

    fun milkSlip(
        ctx: Context,
        m: MilkEntry,
        cow: Cow?
    ) {

        val doc = PdfDocument()

        val page = doc.startPage(
            PdfDocument.PageInfo.Builder(
                420,
                595,
                1
            ).create()
        )

        val c = page.canvas

        val green =
            android.graphics.Color.parseColor("#2E7D32")

        val lightGreen =
            android.graphics.Color.parseColor("#E8F5E9")

        val title = Paint().apply {

            textSize = 24f
            isFakeBoldText = true
            color = green
        }

        val p = Paint().apply {
            textSize = 14f
        }

        val box = Paint().apply {
            color = lightGreen
        }

        // Header
        c.drawRect(
            0f,
            0f,
            420f,
            90f,
            box
        )

        c.drawText(
            "🐄 Ksheera-Sagara",
            30f,
            50f,
            title
        )

        c.drawText(
            "Digital Milk Slip",
            30f,
            75f,
            p
        )

        var y = 130f

        fun row(
            k: String,
            v: String
        ) {

            c.drawText(
                k,
                40f,
                y,
                p
            )

            c.drawText(
                v,
                220f,
                y,
                p
            )

            y += 28f
        }

        row("Slip ID", "MS-${m.id}")
        row("Date", m.date)
        row("Cow", cow?.name ?: "-")
        row("Milk", "%.1f L".format(m.liters))
        row("Fat", "%.1f".format(m.fat))
        row("SNF", "%.1f".format(m.snf))
        row("Rate", "₹%.1f".format(m.rate))

        y += 20f

        c.drawText(
            "Total Amount:",
            40f,
            y,
            title
        )

        c.drawText(
            "₹%.0f".format(m.amount),
            220f,
            y,
            title
        )

        doc.finishPage(page)

        val f = out(
            ctx,
            "milk_slip_${m.id}.pdf"
        )

        FileOutputStream(f).use {
            doc.writeTo(it)
        }

        doc.close()

        openPdf(ctx, f)
    }

    // ─────────────────────────────
    // Monthly Report PDF
    // ─────────────────────────────

    fun monthly(
        ctx: Context,
        monthKey: String,
        milk: List<MilkEntry>,
        exp: List<Expense>,
        cows: List<Cow>
    ) {

        val mm = milk.filter {
            it.date.startsWith(monthKey)
        }

        val ee = exp.filter {
            it.date.startsWith(monthKey)
        }

        val s = Analytics.summary(mm, ee)

        val doc = PdfDocument()

        val page = doc.startPage(
            PdfDocument.PageInfo.Builder(
                595,
                842,
                1
            ).create()
        )

        val c = page.canvas

        val green =
            android.graphics.Color.parseColor("#2E7D32")

        val lightGreen =
            android.graphics.Color.parseColor("#E8F5E9")

        val dark =
            android.graphics.Color.parseColor("#1B1B1B")

        val title = Paint().apply {

            textSize = 28f
            isFakeBoldText = true
            color = green
        }

        val h = Paint().apply {

            textSize = 18f
            isFakeBoldText = true
            color = green
        }

        val p = Paint().apply {

            textSize = 14f
            color = dark
        }

        val box = Paint().apply {
            color = lightGreen
        }

        val linePaint = Paint().apply {

            color = green
            strokeWidth = 2f
        }

        // Header
        c.drawRect(
            0f,
            0f,
            595f,
            110f,
            box
        )

        c.drawText(
            "🐄 Ksheera-Sagara",
            40f,
            58f,
            title
        )

        c.drawText(
            "AI Powered Dairy Analytics Report",
            42f,
            88f,
            p
        )

        val date = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(Date())

        c.drawText(
            "Generated: $date",
            390f,
            88f,
            p
        )

        c.drawLine(
            40f,
            110f,
            555f,
            110f,
            linePaint
        )

        var y = 140f

        // Summary Boxes
        fun summaryBox(
            x: Float,
            title: String,
            value: String
        ) {

            c.drawRoundRect(
                x,
                y,
                x + 110f,
                y + 70f,
                18f,
                18f,
                box
            )

            c.drawText(
                title,
                x + 12f,
                y + 28f,
                p
            )

            c.drawText(
                value,
                x + 12f,
                y + 55f,
                h
            )
        }

        summaryBox(
            40f,
            "Milk",
            "%.1f L".format(s.liters)
        )

        summaryBox(
            170f,
            "Income",
            "₹%.0f".format(s.income)
        )

        summaryBox(
            300f,
            "Expense",
            "₹%.0f".format(s.expense)
        )

        summaryBox(
            430f,
            "Profit",
            "₹%.0f".format(s.profit)
        )

        y += 120f

        // Expense Breakdown
        c.drawText(
            "Expense Breakdown",
            40f,
            y,
            h
        )

        y += 30f

        Analytics.expenseByCategory(ee)
            .forEach { (k, v) ->

                c.drawText(
                    k.replaceFirstChar {
                        it.uppercase()
                    },
                    55f,
                    y,
                    p
                )

                c.drawText(
                    "₹%.2f".format(v),
                    400f,
                    y,
                    p
                )

                y += 24f
            }

        y += 30f

        // Cow Performance
        c.drawText(
            "Cow Performance",
            40f,
            y,
            h
        )

        y += 30f

        cows.forEach { cow ->

            val total =
                mm.filter {
                    it.cowId == cow.id
                }.sumOf {
                    it.amount
                }

            val liters =
                mm.filter {
                    it.cowId == cow.id
                }.sumOf {
                    it.liters
                }

            c.drawRoundRect(
                40f,
                y - 22f,
                555f,
                y + 10f,
                12f,
                12f,
                box
            )

            c.drawText(
                cow.name,
                55f,
                y,
                h
            )

            c.drawText(
                "%.1f L".format(liters),
                260f,
                y,
                p
            )

            c.drawText(
                "₹%.0f".format(total),
                420f,
                y,
                p
            )

            y += 42f
        }

        y += 20f

        // AI Insights
        c.drawText(
            "AI Smart Insights",
            40f,
            y,
            h
        )

        y += 30f

        Analytics.suggestions(
            "en",
            mm,
            ee
        ).take(4).forEach {

            c.drawText(
                "• $it",
                55f,
                y,
                p
            )

            y += 24f
        }

        // Footer
        c.drawLine(
            40f,
            790f,
            555f,
            790f,
            linePaint
        )

        c.drawText(
            "Generated by Ksheera-Sagara AI Dairy Analytics Platform",
            105f,
            815f,
            p
        )

        doc.finishPage(page)

        val f = out(
            ctx,
            "monthly_${monthKey}.pdf"
        )

        FileOutputStream(f).use {
            doc.writeTo(it)
        }

        doc.close()

        openPdf(ctx, f)
    }
}