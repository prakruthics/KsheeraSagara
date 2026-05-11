package com.ksheerasagara.app.util

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

object Strings {
    private val en = mapOf(
        "app" to "Ksheera-Sagara",
        "tagline" to "Dairy Profit/Loss Calculator",
        "splash_tag" to "Smart dairy, simple profits",
        "nav_home" to "Home", "nav_add" to "Add", "nav_cows" to "Cows",
        "nav_reports" to "Reports", "nav_chat" to "Assistant", "nav_settings" to "Settings",
        "search" to "Search cows, entries, expenses…",
        "income" to "Income", "expense" to "Expenses", "profit" to "Net Profit",
        "today" to "Today", "this_month" to "This Month",
        "add_milk" to "Add Milk Entry", "add_expense" to "Add Expense",
        "liters" to "Liters", "fat" to "Fat %", "snf" to "SNF", "rate" to "Rate / L",
        "amount" to "Amount", "category" to "Category", "notes" to "Notes",
        "cow" to "Cow", "save" to "Save", "cancel" to "Cancel",
        "smart_suggestions" to "Smart Suggestions",
        "no_data" to "No data yet — add your first entry",
        "language" to "Language", "theme" to "Theme", "dark" to "Dark", "light" to "Light",
        "reset_data" to "Reset all data", "about" to "About",
        "share_pdf" to "Share PDF", "milk_slip" to "Milk Slip",
        "monthly_report" to "Monthly Report",
        "ask_anything" to "Ask anything about your dairy…",
        "send" to "Send",
        "q_improve_profit" to "Improve profit",
        "q_best_cow" to "Best cow",
        "q_reduce_cost" to "Reduce cost",
        "fodder" to "Fodder", "medical" to "Medical", "labor" to "Labor",
        "electricity" to "Electricity", "other" to "Other",
        "expense_breakdown" to "Expense Breakdown",
        "profit_trend" to "Profit Trend (14d)",
        "voice" to "Voice",
        // New premium strings
        "greeting_morning" to "Good Morning, Farmer 🌅",
        "greeting_afternoon" to "Good Afternoon, Farmer ☀️",
        "greeting_evening" to "Good Evening, Farmer 🌙",
        "financial_health" to "Financial Health",
        "profit_per_liter" to "Profit / Liter",
        "cost_per_liter" to "Cost / Liter",
        "cow_profitability" to "Cow-wise Profitability",
        "total_liters" to "Total Liters",
        "avg_rate" to "Avg Rate",
        "rank" to "Rank",
        "dashboard_subtitle" to "Your dairy at a glance",
        "no_cows_yet" to "Add cows to see profitability",
        "excellent" to "Excellent",
        "good" to "Good",
        "fair" to "Fair",
        "warning" to "Warning",
        "critical" to "Critical",
        "monthly_overview" to "Monthly Overview",
        "quick_actions" to "Quick Actions",
        "view_all" to "View All",
        "performance" to "Performance",
        "q_yield_tips" to "Yield tips",
        "q_market_info" to "Market info",
        "ai_greeting" to "👋 I'm your dairy finance assistant. Ask me about profits, costs, or cow performance!",
    )
    private val kn = mapOf(
        "app" to "ಕ್ಷೀರ-ಸಾಗರ",
        "tagline" to "ಹೈನುಗಾರಿಕೆ ಲಾಭ/ನಷ್ಟ ಲೆಕ್ಕಾಚಾರ",
        "splash_tag" to "ಸ್ಮಾರ್ಟ್ ಹೈನುಗಾರಿಕೆ, ಸುಲಭ ಲಾಭ",
        "nav_home" to "ಮುಖಪುಟ", "nav_add" to "ಸೇರಿಸಿ", "nav_cows" to "ಗೋವುಗಳು",
        "nav_reports" to "ವರದಿ", "nav_chat" to "ಸಹಾಯಕ", "nav_settings" to "ಸೆಟ್ಟಿಂಗ್ಸ್",
        "search" to "ಗೋವು, ನಮೂದು, ವೆಚ್ಚಗಳನ್ನು ಹುಡುಕಿ…",
        "income" to "ಆದಾಯ", "expense" to "ವೆಚ್ಚ", "profit" to "ನಿವ್ವಳ ಲಾಭ",
        "today" to "ಇಂದು", "this_month" to "ಈ ತಿಂಗಳು",
        "add_milk" to "ಹಾಲಿನ ನಮೂದು", "add_expense" to "ವೆಚ್ಚ ಸೇರಿಸಿ",
        "liters" to "ಲೀಟರ್", "fat" to "ಫ್ಯಾಟ್ %", "snf" to "ಎಸ್ಎನ್ಎಫ್", "rate" to "ದರ / ಲೀ",
        "amount" to "ಮೊತ್ತ", "category" to "ವರ್ಗ", "notes" to "ಟಿಪ್ಪಣಿ",
        "cow" to "ಗೋವು", "save" to "ಉಳಿಸಿ", "cancel" to "ರದ್ದು",
        "smart_suggestions" to "ಸ್ಮಾರ್ಟ್ ಸಲಹೆಗಳು",
        "no_data" to "ಇನ್ನೂ ಡೇಟಾ ಇಲ್ಲ — ಮೊದಲ ನಮೂದು ಸೇರಿಸಿ",
        "language" to "ಭಾಷೆ", "theme" to "ಥೀಮ್", "dark" to "ಕಪ್ಪು", "light" to "ಬಿಳಿ",
        "reset_data" to "ಎಲ್ಲ ಡೇಟಾ ಅಳಿಸಿ", "about" to "ಬಗ್ಗೆ",
        "share_pdf" to "ಪಿಡಿಎಫ್ ಹಂಚಿ", "milk_slip" to "ಹಾಲಿನ ಸ್ಲಿಪ್",
        "monthly_report" to "ಮಾಸಿಕ ವರದಿ",
        "ask_anything" to "ನಿಮ್ಮ ಹೈನುಗಾರಿಕೆಯ ಬಗ್ಗೆ ಕೇಳಿ…",
        "send" to "ಕಳುಹಿಸಿ",
        "q_improve_profit" to "ಲಾಭ ಹೆಚ್ಚಿಸಿ",
        "q_best_cow" to "ಉತ್ತಮ ಗೋವು",
        "q_reduce_cost" to "ವೆಚ್ಚ ಕಡಿಮೆ",
        "fodder" to "ಆಹಾರ", "medical" to "ಔಷಧ", "labor" to "ಕೆಲಸಗಾರ",
        "electricity" to "ವಿದ್ಯುತ್", "other" to "ಇತರೆ",
        "expense_breakdown" to "ವೆಚ್ಚ ವಿಭಜನೆ",
        "profit_trend" to "ಲಾಭದ ಪ್ರವೃತ್ತಿ (14 ದಿನ)",
        "voice" to "ಧ್ವನಿ",
        // New premium strings
        "greeting_morning" to "ಶುಭೋದಯ, ರೈತರೇ 🌅",
        "greeting_afternoon" to "ಶುಭ ಮಧ್ಯಾಹ್ನ, ರೈತರೇ ☀️",
        "greeting_evening" to "ಶುಭ ಸಂಜೆ, ರೈತರೇ 🌙",
        "financial_health" to "ಆರ್ಥಿಕ ಆರೋಗ್ಯ",
        "profit_per_liter" to "ಲೀಟರ್ ಲಾಭ",
        "cost_per_liter" to "ಲೀಟರ್ ವೆಚ್ಚ",
        "cow_profitability" to "ಗೋವುವಾರು ಲಾಭ",
        "total_liters" to "ಒಟ್ಟು ಲೀಟರ್",
        "avg_rate" to "ಸರಾಸರಿ ದರ",
        "rank" to "ಶ್ರೇಣಿ",
        "dashboard_subtitle" to "ನಿಮ್ಮ ಡೈರಿ ಒಂದೇ ನೋಟದಲ್ಲಿ",
        "no_cows_yet" to "ಲಾಭ ನೋಡಲು ಗೋವು ಸೇರಿಸಿ",
        "excellent" to "ಅತ್ಯುತ್ತಮ",
        "good" to "ಉತ್ತಮ",
        "fair" to "ಸಾಧಾರಣ",
        "warning" to "ಎಚ್ಚರಿಕೆ",
        "critical" to "ಅಪಾಯ",
        "monthly_overview" to "ಮಾಸಿಕ ವಿವರ",
        "quick_actions" to "ತ್ವರಿತ ಕ್ರಿಯೆಗಳು",
        "view_all" to "ಎಲ್ಲಾ ನೋಡಿ",
        "performance" to "ಕಾರ್ಯಕ್ಷಮತೆ",
        "q_yield_tips" to "ಇಳುವರಿ ಸಲಹೆ",
        "q_market_info" to "ಮಾರುಕಟ್ಟೆ ಮಾಹಿತಿ",
        "ai_greeting" to "👋 ನಾನು ನಿಮ್ಮ ಡೈರಿ ಹಣಕಾಸು ಸಹಾಯಕ. ಲಾಭ, ವೆಚ್ಚ ಅಥವಾ ಗೋವಿನ ಕಾರ್ಯಕ್ಷಮತೆ ಬಗ್ಗೆ ಕೇಳಿ!",
    )
    fun get(lang: String, key: String): String =
        (if (lang == "kn") kn[key] else en[key]) ?: en[key] ?: key
}

val LocalLang = compositionLocalOf { "en" }

@Composable
fun rememberLang(ctx: Context): MutableState<String> {
    val sp = ctx.getSharedPreferences("ks", Context.MODE_PRIVATE)
    val s = remember { mutableStateOf(sp.getString("lang", "en") ?: "en") }
    LaunchedEffect(s.value) { sp.edit().putString("lang", s.value).apply() }
    return s
}

@Composable
fun tr(key: String): String {
    val lang = LocalLang.current
    return Strings.get(lang, key)
}
