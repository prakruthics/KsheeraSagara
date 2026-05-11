package com.ksheerasagara.app.ui.screens

import android.graphics.Color as AColor
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.ksheerasagara.app.ui.components.*
import com.ksheerasagara.app.util.Analytics
import com.ksheerasagara.app.util.LocalLang
import com.ksheerasagara.app.util.Strings
import com.ksheerasagara.app.util.tr
import com.ksheerasagara.app.viewmodel.KsState
import java.util.Calendar

@Composable
fun DashboardScreen(state: KsState) {
    val lang = LocalLang.current
    val monthKey = Analytics.thisMonthKey()

    val s = Analytics.summary(state.milk, state.expenses, monthKey)

    val byCat = Analytics.expenseByCategory(
        state.expenses.filter { Analytics.monthOf(it.date) == monthKey }
    )

    val daily = Analytics.dailyProfit(state.milk, state.expenses, 14)

    val sugg = Analytics.suggestions(lang, state.milk, state.expenses)

    val healthScore = Analytics.financialHealthScore(state.milk, state.expenses)
    val healthLabel = Analytics.financialHealthLabel(healthScore, lang)

    val ppl = Analytics.profitPerLiter(state.milk, state.expenses, monthKey)
    val cpl = if (s.liters > 0) s.expense / s.liters else 0.0

    val cowProf = Analytics.cowProfitability(state.cows, state.milk, state.expenses, monthKey)
    val bestCow = Analytics.bestCow(state.cows, state.milk)

    // Time-based greeting
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greetingKey = when {
        hour < 12 -> "greeting_morning"
        hour < 17 -> "greeting_afternoon"
        else -> "greeting_evening"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        /* ── Greeting ── */
        Column {
            Text(
                tr(greetingKey),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                tr("dashboard_subtitle"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        /* ── Hero Banner Card ── */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = Color(0x1A2E7D32))
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1A6B3C), Color(0xFF4CAF50), Color(0xFF2E7D32))
                    )
                )
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "🐄 ${tr("app")}",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        tr("tagline"),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "📅 $monthKey",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                // Financial health mini gauge
                FinancialHealthGauge(
                    score = healthScore,
                    label = healthLabel
                )
            }
        }

        /* ── Stats Row: Income, Expense ── */
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            StatCard(
                tr("income"),
                "₹${"%.0f".format(s.income)}",
                listOf(Color(0xFF1A6B3C), Color(0xFF4CAF50)),
                Modifier.weight(1f),
                icon = Icons.Default.TrendingUp
            )
            StatCard(
                tr("expense"),
                "₹${"%.0f".format(s.expense)}",
                listOf(Color(0xFFB23A48), Color(0xFFE57373)),
                Modifier.weight(1f),
                icon = Icons.Default.TrendingDown
            )
        }

        /* ── Profit + Liters Row ── */
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            StatCard(
                tr("profit"),
                "₹${"%.0f".format(s.profit)}",
                if (s.profit >= 0) listOf(Color(0xFF1565C0), Color(0xFF42A5F5))
                else listOf(Color(0xFFB23A48), Color(0xFFE57373)),
                Modifier.weight(1f),
                icon = if (s.profit >= 0) Icons.Default.AccountBalance else Icons.Default.Warning
            )
            StatCard(
                tr("total_liters"),
                "${"%.1f".format(s.liters)} L",
                listOf(Color(0xFF6D4C41), Color(0xFFA1887F)),
                Modifier.weight(1f),
                icon = Icons.Default.Opacity
            )
        }

        /* ── Profit Per Liter Card ── */
        SectionHeader(
            title = tr("profit_per_liter"),
            icon = Icons.Default.BarChart
        )
        ProfitPerLiterCard(
            profitPerLiter = ppl,
            costPerLiter = cpl
        )

        /* ── Cow-wise Profitability ── */
        SectionHeader(
            title = tr("cow_profitability"),
            icon = Icons.Default.Pets
        )
        if (cowProf.isEmpty()) {
            KsCard {
                EmptyState(tr("no_cows_yet"))
            }
        } else {
            KsCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    cowProf.forEach { cp ->
                        CowProfitRow(
                            rank = cp.rank,
                            name = cp.cow.name,
                            liters = cp.totalLiters,
                            income = cp.totalIncome,
                            profitPerLiter = cp.profitPerLiter,
                            isBest = bestCow?.id == cp.cow.id
                        )
                    }
                }
            }
        }

        /* ── Profit Trend Chart ── */
        SectionHeader(
            title = tr("profit_trend"),
            icon = Icons.Default.ShowChart
        )
        KsCard {
            AndroidView(
                factory = { ctx ->
                    LineChart(ctx).apply {
                        description.isEnabled = false
                        legend.isEnabled = false
                        axisRight.isEnabled = false
                        setTouchEnabled(true)
                        setDrawGridBackground(false)
                        xAxis.setDrawGridLines(false)
                        axisLeft.setDrawGridLines(true)
                        axisLeft.gridColor = AColor.parseColor("#E0E0E0")
                        axisLeft.textColor = AColor.parseColor("#888888")
                        xAxis.textColor = AColor.parseColor("#888888")
                        xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                        setExtraOffsets(8f, 8f, 8f, 12f)
                        minimumHeight = 500
                    }
                },
                update = { ch ->
                    val entries = daily.mapIndexed { i, p ->
                        Entry(i.toFloat(), p.second.toFloat())
                    }
                    val ds = LineDataSet(entries, "Profit").apply {
                        color = AColor.parseColor("#2E7D32")
                        lineWidth = 3f
                        setDrawCircles(true)
                        circleRadius = 4f
                        setCircleColor(AColor.parseColor("#2E7D32"))
                        circleHoleColor = AColor.WHITE
                        circleHoleRadius = 2f
                        setDrawValues(false)
                        setDrawFilled(true)
                        fillColor = AColor.parseColor("#C8E6C9")
                        mode = LineDataSet.Mode.CUBIC_BEZIER
                        cubicIntensity = 0.15f
                    }
                    ch.data = LineData(ds)
                    ch.xAxis.valueFormatter = IndexAxisValueFormatter(
                        daily.map { it.first.substring(5) }
                    )
                    ch.xAxis.granularity = 1f
                    ch.xAxis.labelRotationAngle = -30f
                    ch.animateXY(600, 800)
                    ch.invalidate()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }

        /* ── Expense Breakdown ── */
        SectionHeader(
            title = tr("expense_breakdown"),
            icon = Icons.Default.PieChart
        )
        KsCard {
            if (byCat.isEmpty()) {
                Text(
                    tr("no_data"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Category legend
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val colors = listOf("#2E7D32", "#B23A48", "#F5C842", "#6D4C41", "#1976D2")
                    byCat.keys.forEachIndexed { i, cat ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Color(
                                            android.graphics.Color.parseColor(
                                                colors[i % colors.size]
                                            )
                                        )
                                    )
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                Strings.get(lang, cat),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }

                AndroidView(
                    factory = { ctx ->
                        PieChart(ctx).apply {
                            description.isEnabled = false
                            setUsePercentValues(true)
                            setEntryLabelColor(AColor.DKGRAY)
                            setEntryLabelTextSize(10f)
                            setHoleColor(AColor.TRANSPARENT)
                            holeRadius = 55f
                            transparentCircleRadius = 60f
                            legend.isEnabled = false
                            setDrawCenterText(true)
                            centerText = "Expenses"
                            setCenterTextColor(AColor.parseColor("#555555"))
                            setCenterTextSize(12f)
                            minimumHeight = 500
                        }
                    },
                    update = { ch ->
                        val entries = byCat.map { (k, v) ->
                            PieEntry(v.toFloat(), Strings.get(lang, k))
                        }
                        val ds = PieDataSet(entries, "").apply {
                            colors = listOf(
                                "#2E7D32", "#B23A48", "#F5C842", "#6D4C41", "#1976D2"
                            ).map { AColor.parseColor(it) }
                            valueTextColor = AColor.WHITE
                            valueTextSize = 11f
                            sliceSpace = 2f
                        }
                        ch.data = PieData(ds)
                        ch.animateY(800)
                        ch.invalidate()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )
            }
        }

        /* ── Smart Suggestions ── */
        SectionHeader(
            title = tr("smart_suggestions"),
            icon = Icons.Default.TipsAndUpdates
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            sugg.forEach { suggestion ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF6EEDC))
                        .padding(horizontal = 14.dp, vertical = 10.dp),

                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text =
                            when {
                                "profit" in suggestion.lowercase() -> "🟢"
                                "cost" in suggestion.lowercase() -> "🌾"
                                "best" in suggestion.lowercase() -> "🏆"
                                "underperform" in suggestion.lowercase() -> "⚠️"
                                else -> "💡"
                            },
                        fontSize = 16.sp
                    )

                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4A4036),
                        lineHeight = 20.sp
                    )
                }
            }
            }


        Spacer(Modifier.height(20.dp))
    }
}