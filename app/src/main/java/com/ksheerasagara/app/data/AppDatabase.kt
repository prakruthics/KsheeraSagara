package com.ksheerasagara.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ksheerasagara.app.data.dao.*
import com.ksheerasagara.app.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.sqlite.db.SupportSQLiteDatabase
import java.text.SimpleDateFormat
import java.util.*

@Database(entities = [Cow::class, MilkEntry::class, Expense::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cowDao(): CowDao
    abstract fun milkDao(): MilkDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(ctx: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(ctx.applicationContext, AppDatabase::class.java, "ks.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch { seed(get(ctx)) }
                    }
                })
                .build().also { INSTANCE = it }
        }

        private suspend fun seed(db: AppDatabase) {
            val c1 = db.cowDao().insert(Cow(name = "Ganga", breed = "HF"))
            val c2 = db.cowDao().insert(Cow(name = "Lakshmi", breed = "Jersey"))
            val cal = Calendar.getInstance()
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            for (i in 13 downTo 0) {
                val c = cal.clone() as Calendar
                c.add(Calendar.DAY_OF_YEAR, -i)
                val d = fmt.format(c.time)
                listOf(c1 to 0, c2 to 1).forEach { (cid, idx) ->
                    val liters = 8.0 + Math.random() * 4 + idx
                    val rate = 32.0 + Math.random() * 4
                    db.milkDao().insert(MilkEntry(date = d, cowId = cid,
                        liters = "%.1f".format(liters).toDouble(),
                        fat = "%.1f".format(3.5 + Math.random()).toDouble(),
                        snf = "%.1f".format(8 + Math.random()).toDouble(),
                        rate = "%.1f".format(rate).toDouble(),
                        amount = (liters * rate).toInt().toDouble()))
                }
                if (i % 3 == 0) db.expenseDao().insert(Expense(date = d, category = "fodder", amount = 250.0))
                if (i % 5 == 0) db.expenseDao().insert(Expense(date = d, category = "labor", amount = 200.0))
                if (i % 7 == 0) db.expenseDao().insert(Expense(date = d, category = "medical", amount = 180.0))
            }
        }
    }
}
