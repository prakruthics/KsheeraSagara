package com.ksheerasagara.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cows")
data class Cow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val breed: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "milk")
data class MilkEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,           // yyyy-MM-dd
    val cowId: Long,
    val liters: Double,
    val fat: Double,
    val snf: Double,
    val rate: Double,
    val amount: Double
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val category: String,       // fodder | medical | labor | electricity | other
    val amount: Double,
    val notes: String? = null,
    val cowId: Long? = null
)
