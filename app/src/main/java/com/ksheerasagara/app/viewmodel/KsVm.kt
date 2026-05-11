package com.ksheerasagara.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksheerasagara.app.KsApp
import com.ksheerasagara.app.data.entity.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KsState(
    val cows: List<Cow> = emptyList(),
    val milk: List<MilkEntry> = emptyList(),
    val expenses: List<Expense> = emptyList()
)

class KsVm : ViewModel() {
    private val db = KsApp.instance.db
    val state = combine(db.cowDao().all(), db.milkDao().all(), db.expenseDao().all()) { c, m, e ->
        KsState(c, m, e)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, KsState())

    fun addCow(name: String, breed: String?) = viewModelScope.launch { db.cowDao().insert(Cow(name = name, breed = breed)) }
    fun deleteCow(c: Cow) = viewModelScope.launch { db.cowDao().delete(c) }
    fun addMilk(m: MilkEntry) = viewModelScope.launch { db.milkDao().insert(m) }
    fun updateMilk(m: MilkEntry) = viewModelScope.launch { db.milkDao().update(m) }
    fun deleteMilk(m: MilkEntry) = viewModelScope.launch { db.milkDao().delete(m) }
    fun addExpense(e: Expense) = viewModelScope.launch { db.expenseDao().insert(e) }
    fun updateExpense(e: Expense) = viewModelScope.launch { db.expenseDao().update(e) }
    fun deleteExpense(e: Expense) = viewModelScope.launch { db.expenseDao().delete(e) }
    fun resetAll() = viewModelScope.launch {
        state.value.milk.forEach { db.milkDao().delete(it) }
        state.value.expenses.forEach { db.expenseDao().delete(it) }
        state.value.cows.forEach { db.cowDao().delete(it) }
    }
}
