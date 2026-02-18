package com.example.invsys.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "customer_name")
    val name: String,

    @ColumnInfo(name = "customer_email")
    val email: String? = null,

    @ColumnInfo(name = "customer_phone")
    val phone: String? = null,

    @ColumnInfo(name = "customer_notes")
    val notes: String? = null
)
