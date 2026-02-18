package com.example.invsys.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Insert
    fun insert(item: Item): Long 
    @Update
    fun update(item: Item): Int 

    @Delete
    fun delete(item: Item): Int 

    @Query("SELECT * FROM items WHERE id = :id")
    fun getItemById(id: Int): Flow<Item>

    @Query("SELECT * FROM items ORDER BY item_name ASC")
    fun getAllItems(): Flow<List<Item>>
}
