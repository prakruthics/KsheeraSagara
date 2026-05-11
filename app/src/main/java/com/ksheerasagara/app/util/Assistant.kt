package com.ksheerasagara.app.util

import com.ksheerasagara.app.data.entity.MilkEntry
import com.ksheerasagara.app.data.entity.Cow
import com.ksheerasagara.app.data.entity.Expense

object Assistant {
    fun reply(lang: String, q: String, cows: List<Cow>, milk: List<MilkEntry>, exp: List<Expense>): String {
        val isKn = lang == "kn"
        val s = Analytics.summary(milk, exp, Analytics.thisMonthKey())
        val ql = q.lowercase()
        return when {
            "best" in ql || "ಉತ್ತಮ" in q || "best cow" in ql -> {
                val c = Analytics.bestCow(cows, milk)
                if (c == null) (if (isKn) "ಗೋವುಗಳಿಲ್ಲ." else "No cows yet.")
                else {
                    val cowMilk = milk.filter { it.cowId == c.id }
                    val totalL = cowMilk.sumOf { it.liters }
                    val totalAmt = cowMilk.sumOf { it.amount }
                    if (isKn) "🏆 ಅತ್ಯುತ್ತಮ ಗೋವು: ${c.name}\n📊 ಒಟ್ಟು: ${"%.1f".format(totalL)}L • ₹${"%.0f".format(totalAmt)}\nಈ ಗೋವು ಅತ್ಯಧಿಕ ಆದಾಯ ತರುತ್ತಿದೆ."
                    else "🏆 Best cow: ${c.name}\n📊 Total: ${"%.1f".format(totalL)}L • ₹${"%.0f".format(totalAmt)}\nThis cow brings the highest revenue."
                }
            }
            "profit" in ql || "ಲಾಭ" in q -> {
                val ppl = Analytics.profitPerLiter(milk, exp, Analytics.thisMonthKey())
                val healthScore = Analytics.financialHealthScore(milk, exp)
                val healthLabel = Analytics.financialHealthLabel(healthScore, lang)
                if (isKn) "📈 ಈ ತಿಂಗಳು ಲಾಭ: ₹${"%.0f".format(s.profit)}\n💧 ಪ್ರತಿ ಲೀಟರ್ ಲಾಭ: ₹${"%.1f".format(ppl)}\n💚 ಆರ್ಥಿಕ ಆರೋಗ್ಯ: $healthLabel ($healthScore/100)"
                else "📈 Profit this month: ₹${"%.0f".format(s.profit)}\n💧 Profit per liter: ₹${"%.1f".format(ppl)}\n💚 Financial health: $healthLabel ($healthScore/100)"
            }
            "cost" in ql || "reduce" in ql || "ವೆಚ್ಚ" in q -> {
                val byCat = Analytics.expenseByCategory(exp.filter { Analytics.monthOf(it.date) == Analytics.thisMonthKey() })
                val topCat = byCat.maxByOrNull { it.value }
                val topInfo = if (topCat != null) "\n📋 Largest expense: ${Strings.get(lang, topCat.key)} (₹${"%.0f".format(topCat.value)})" else ""
                if (isKn)
                    "💡 ವೆಚ್ಚ ಕಡಿಮೆ ಮಾಡಲು:\n• ಆಹಾರವನ್ನು ಸಗಟು ಖರೀದಿಸಿ\n• ಹಸಿರು ಮೇವು ಬೆಳೆಯಿರಿ\n• ತಡೆಗಟ್ಟುವ ಆರೈಕೆ ಮಾಡಿ\n• ಸೋಲಾರ್ ಶಕ್ತಿ ಪರಿಗಣಿಸಿ$topInfo"
                else "💡 To reduce costs:\n• Buy fodder in bulk\n• Grow green fodder\n• Focus on preventive vet care\n• Consider solar energy$topInfo"
            }
            "improve" in ql || "yield" in ql || "ಇಳುವರಿ" in q -> {
                if (isKn)
                    "🐄 ಇಳುವರಿ ಹೆಚ್ಚಿಸಲು:\n• ಸಮತೋಲಿತ ಆಹಾರ ನೀಡಿ\n• 8+ ಗಂಟೆ ವಿಶ್ರಾಂತಿ ಕೊಡಿ\n• ಸ್ವಚ್ಛ ನೀರು (50-80L/ದಿನ)\n• ನಿಯಮಿತ ಹಾಲಿನ ಸಮಯ (12hr ಅಂತರ)\n• ಒತ್ತಡ ಕಡಿಮೆ ವಾತಾವರಣ"
                else "🐄 To improve yield:\n• Provide balanced nutrition\n• Allow 8+ hours rest\n• Clean water (50-80L/day)\n• Regular milking schedule (12hr gap)\n• Stress-free environment"
            }
            "market" in ql || "price" in ql || "ಮಾರುಕಟ್ಟೆ" in q -> {
                val avgRate = if (s.liters > 0) s.income / s.liters else 0.0
                if (isKn)
                    "📊 ಮಾರುಕಟ್ಟೆ ಮಾಹಿತಿ:\n• ನಿಮ್ಮ ಸರಾಸರಿ ದರ: ₹${"%.1f".format(avgRate)}/L\n• ಫ್ಯಾಟ್ ಹೆಚ್ಚಿಸಿ ₹2-5/L ಹೆಚ್ಚು ಪಡೆಯಿರಿ\n• ಡೈರಿ ಸಹಕಾರ ಸಂಘ ಸೇರಿ ಉತ್ತಮ ಬೆಲೆ ಪಡೆಯಿರಿ"
                else "📊 Market insights:\n• Your avg rate: ₹${"%.1f".format(avgRate)}/L\n• Higher fat can earn ₹2-5/L more\n• Join dairy cooperatives for better rates"
            }
            "health" in ql || "ಆರೋಗ್ಯ" in q -> {
                val score = Analytics.financialHealthScore(milk, exp)
                val label = Analytics.financialHealthLabel(score, lang)
                if (isKn)
                    "💚 ನಿಮ್ಮ ಡೈರಿ ಆರ್ಥಿಕ ಆರೋಗ್ಯ: $label ($score/100)\n\n📊 ಆದಾಯ: ₹${"%.0f".format(s.income)}\n📊 ವೆಚ್ಚ: ₹${"%.0f".format(s.expense)}\n📊 ಲಾಭ: ₹${"%.0f".format(s.profit)}\n📊 ಒಟ್ಟು ಹಾಲು: ${"%.1f".format(s.liters)}L"
                else "💚 Your dairy financial health: $label ($score/100)\n\n📊 Income: ₹${"%.0f".format(s.income)}\n📊 Expenses: ₹${"%.0f".format(s.expense)}\n📊 Profit: ₹${"%.0f".format(s.profit)}\n📊 Total milk: ${"%.1f".format(s.liters)}L"
            }
            else -> Analytics.suggestions(lang, milk, exp).joinToString("\n")
        }
    }
}
