package com.example.invsys.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "item_name")
    val name: String,

    @ColumnInfo(name = "item_price")
    val price: Double,

    @ColumnInfo(name = "item_quantity")
    val quantity: Double,

    @ColumnInfo(name = "item_unit")
    val unit: String,

    @ColumnInfo(name = "item_currency")
    val currency: String
)
