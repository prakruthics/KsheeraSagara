package com.ksheerasagara.app.data.dao

import androidx.room.*
import com.ksheerasagara.app.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CowDao {
    @Query("SELECT * FROM cows ORDER BY createdAt DESC")
    fun all(): Flow<List<Cow>>
    @Insert suspend fun insert(c: Cow): Long
    @Delete suspend fun delete(c: Cow)
}

@Dao
interface MilkDao {
    @Query("SELECT * FROM milk ORDER BY date DESC, id DESC")
    fun all(): Flow<List<MilkEntry>>
    @Insert suspend fun insert(m: MilkEntry): Long
    @Update suspend fun update(m: MilkEntry)
    @Delete suspend fun delete(m: MilkEntry)
    @Query("SELECT * FROM milk WHERE id = :id") suspend fun byId(id: Long): MilkEntry?
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun all(): Flow<List<Expense>>
    @Insert suspend fun insert(e: Expense): Long
    @Update suspend fun update(e: Expense)
    @Delete suspend fun delete(e: Expense)
}
