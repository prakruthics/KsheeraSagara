package com.ksheerasagara.app.util

import com.ksheerasagara.app.data.entity.MilkEntry
import com.ksheerasagara.app.data.entity.Cow
import com.ksheerasagara.app.data.entity.Expense
import java.text.SimpleDateFormat
import java.util.*

data class Summary(val income: Double, val expense: Double, val profit: Double, val liters: Double)

data class CowProfit(
    val cow: Cow,
    val totalIncome: Double,
    val totalLiters: Double,
    val profitPerLiter: Double,
    val rank: Int
)

object Analytics {
    private val MONTH = SimpleDateFormat("yyyy-MM", Locale.US)
    private val DAY = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun monthOf(date: String): String = date.substring(0, 7)
    fun todayKey(): String = DAY.format(Date())
    fun thisMonthKey(): String = MONTH.format(Date())

    fun summary(milk: List<MilkEntry>, exp: List<Expense>, monthKey: String? = null): Summary {
        val m = if (monthKey == null) milk else milk.filter { monthOf(it.date) == monthKey }
        val e = if (monthKey == null) exp else exp.filter { monthOf(it.date) == monthKey }
        val income = m.sumOf { it.amount }
        val expense = e.sumOf { it.amount }
        val liters = m.sumOf { it.liters }
        return Summary(income, expense, income - expense, liters)
    }

    fun expenseByCategory(exp: List<Expense>): Map<String, Double> =
        exp.groupBy { it.category }.mapValues { it.value.sumOf { e -> e.amount } }

    fun dailyProfit(
        milk: List<MilkEntry>,
        exp: List<Expense>,
        days: Int = 14
    ): List<Pair<String, Double>> {
        val cal = Calendar.getInstance()
        val out = mutableListOf<Pair<String, Double>>()
        for (i in days - 1 downTo 0) {
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            val d = DAY.format(c.time)
            val inc = milk.filter { it.date == d }.sumOf { it.amount }
            val ex = exp.filter { it.date == d }.sumOf { it.amount }
            out += d to (inc - ex)
        }
        return out
    }

    fun bestCow(cows: List<Cow>, milk: List<MilkEntry>): Cow? {
        if (cows.isEmpty()) return null
        return cows.maxByOrNull { c -> milk.filter { it.cowId == c.id }.sumOf { it.amount } }
    }

    /* ── NEW: Profit per liter ── */
    fun profitPerLiter(
        milk: List<MilkEntry>,
        exp: List<Expense>,
        monthKey: String? = null
    ): Double {
        val s = summary(milk, exp, monthKey)
        if (s.liters <= 0) return 0.0
        return s.profit / s.liters
    }

    /* ── NEW: Cow-wise profitability ── */
    fun cowProfitability(
        cows: List<Cow>,
        milk: List<MilkEntry>,
        exp: List<Expense>,
        monthKey: String? = null
    ): List<CowProfit> {
        if (cows.isEmpty()) return emptyList()
        val mm = if (monthKey == null) milk else milk.filter { monthOf(it.date) == monthKey }
        val totalExp =
            (if (monthKey == null) exp else exp.filter { monthOf(it.date) == monthKey }).sumOf { it.amount }
        val totalLitersAll = mm.sumOf { it.liters }.coerceAtLeast(1.0)

        return cows.map { cow ->
            val cowMilk = mm.filter { it.cowId == cow.id }
            val cowLiters = cowMilk.sumOf { it.liters }
            val cowIncome = cowMilk.sumOf { it.amount }
            // Apportion expenses by liter share
            val cowExpense =
                if (totalLitersAll > 0) totalExp * (cowLiters / totalLitersAll) else 0.0
            val cowProfit = cowIncome - cowExpense
            val ppl = if (cowLiters > 0) cowProfit / cowLiters else 0.0
            CowProfit(cow, cowIncome, cowLiters, ppl, 0)
        }
            .sortedByDescending { it.totalIncome }
            .mapIndexed { i, cp -> cp.copy(rank = i + 1) }
    }

    /* ── NEW: Financial health score (0-100) ── */
    fun financialHealthScore(milk: List<MilkEntry>, exp: List<Expense>): Int {
        val s = summary(milk, exp, thisMonthKey())
        if (s.income <= 0 && s.expense <= 0) return 50 // neutral if no data

        var score = 50.0

        // Profit margin factor (max ±30)
        if (s.income > 0) {
            val margin = s.profit / s.income
            score += (margin * 60).coerceIn(-30.0, 30.0)
        }

        // Profit per liter factor (max ±10)
        if (s.liters > 0) {
            val ppl = s.profit / s.liters
            score += (ppl.coerceIn(-10.0, 10.0))
        }

        // Expense ratio factor (max ±10)
        if (s.income > 0) {
            val expRatio = s.expense / s.income
            score += ((1.0 - expRatio) * 20).coerceIn(-10.0, 10.0)
        }

        return score.toInt().coerceIn(0, 100)
    }

    fun financialHealthLabel(score: Int, lang: String): String {
        val isKn = lang == "kn"
        return when {
            score >= 80 -> if (isKn) "ಅತ್ಯುತ್ತಮ" else "Excellent"
            score >= 60 -> if (isKn) "ಉತ್ತಮ" else "Good"
            score >= 40 -> if (isKn) "ಸಾಧಾರಣ" else "Fair"
            score >= 20 -> if (isKn) "ಎಚ್ಚರಿಕೆ" else "Warning"
            else -> if (isKn) "ಅಪಾಯ" else "Critical"
        }
    }

    fun suggestions(lang: String, milk: List<MilkEntry>, exp: List<Expense>): List<String> {

        val s = summary(milk, exp, thisMonthKey())
        val out = mutableListOf<String>()

        val byCat = expenseByCategory(
            exp.filter { monthOf(it.date) == thisMonthKey() }
        )

        val totalExp = byCat.values.sum().coerceAtLeast(1.0)
        val fodderShare = (byCat["fodder"] ?: 0.0) / totalExp

        val isKn = lang == "kn"

        // Profit / Loss
        if (s.profit < 0) {

            out += if (isKn)
                "⚠️ ಈ ತಿಂಗಳು ನಷ್ಟ — ವೆಚ್ಚ ಪರಿಶೀಲಿಸಿ."
            else
                "⚠️ Loss this month — review your expenses."

        } else {

            val ppl = s.profit / s.liters.coerceAtLeast(1.0)

            out += if (isKn)
                "🟢 ಪ್ರತಿ ಲೀಟರ್ ಉತ್ತಮ ಲಾಭ ₹${"%.0f".format(ppl)}."
            else
                "🟢 Healthy profit of ₹${"%.0f".format(ppl)} per liter. Keep it up!"
        }

        // Fodder warning
        if (fodderShare > 0.5) {

            out += if (isKn)
                "🌾 ಆಹಾರ ವೆಚ್ಚ ಹೆಚ್ಚು — ಸಗಟು ಖರೀದಿ ಪರಿಗಣಿಸಿ."
            else
                "🌾 Fodder cost is over 50% of expenses — try home-grown fodder to save up to 30%."
        }

        // Low profit per liter
        if (s.liters > 0 && (s.profit / s.liters) < 5) {

            out += if (isKn)
                "📊 ಪ್ರತಿ ಲೀಟರ್ ಲಾಭ ಕಡಿಮೆ — ಫ್ಯಾಟ್/ಎಸ್ಎನ್ಎಫ್ ಸುಧಾರಿಸಿ."
            else
                "📊 Profit per liter is low — improve Fat/SNF quality."
        }

        // Medical expense
        if ((byCat["medical"] ?: 0.0) > 0.25 * totalExp) {

            out += if (isKn)
                "💊 ವೈದ್ಯಕೀಯ ವೆಚ್ಚ ಹೆಚ್ಚು — ತಡೆಗಟ್ಟುವ ಆರೈಕೆ ಮಾಡಿ."
            else
                "💊 Medical costs are high — focus on preventive care."
        }

        // Average milk rate
        if (s.liters > 0 && s.income > 0) {

            val avgRate = s.income / s.liters

            if (avgRate < 30) {

                out += if (isKn)
                    "💰 ಸರಾಸರಿ ದರ ಕಡಿಮೆ — ಹೆಚ್ಚಿನ ಫ್ಯಾಟ್ ಹೆಚ್ಚು ದರ ತರುತ್ತದೆ."
                else
                    "💰 Average milk rate is low — higher fat content gets better pricing."
            }
        }

        // Electricity
        if ((byCat["electricity"] ?: 0.0) > 0.15 * totalExp) {

            out += if (isKn)
                "⚡ ವಿದ್ಯುತ್ ವೆಚ್ಚ ಹೆಚ್ಚು — ಸೋಲಾರ್ ಪರಿಗಣಿಸಿ."
            else
                "⚡ Electricity cost is high — consider solar options."
        }

        // Cost per liter
        if (s.liters > 0 && s.expense > 0) {

            val costPerLiter = s.expense / s.liters

            if (costPerLiter > 20) {

                out += if (isKn)
                    "📉 ಪ್ರತಿ ಲೀಟರ್ ವೆಚ್ಚ ₹${"%.1f".format(costPerLiter)} — ಕಡಿಮೆ ಮಾಡಿ."
                else
                    "📉 Cost per liter is ₹${"%.1f".format(costPerLiter)} — work on reducing it."
            }

            if (costPerLiter < 12) {

                out += if (isKn)
                    "✨ ಡೈರಿ ಕಾರ್ಯಕ್ಷಮತೆ ಉತ್ತಮವಾಗಿದೆ."
                else
                    "✨ Dairy performance is looking excellent this month."
            }
        }

        // Best cow
        val bestCow = milk
            .groupBy { it.cowId }
            .maxByOrNull { entry ->
                entry.value.sumOf { it.amount }
            }

        if (bestCow != null) {

            out += if (isKn)
                "🏆 ಅತ್ಯುತ್ತಮ ಗೋವು ID: ${bestCow.key}"
            else
                "🏆 Cow ID ${bestCow.key} is your most profitable cow."
        }

        // Empty fallback
        if (out.isEmpty()) {

            out += if (isKn)
                "💡 ಎಲ್ಲವೂ ಸರಿಯಾಗಿ ನಡೆಯುತ್ತಿದೆ."
            else
                "💡 Dairy performance looks stable this month."
        }

        return out
    }
}
