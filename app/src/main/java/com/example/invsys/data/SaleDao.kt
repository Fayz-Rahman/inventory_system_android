package com.example.invsys.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {

    @Insert
    suspend fun insert(sale: Sale): Long

    @Query("SELECT IFNULL(SUM(total_amount), 0) FROM sales WHERE sale_timestamp >= :sinceMillis")
    fun getRevenueSince(sinceMillis: Long): Flow<Double>
}
