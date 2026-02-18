package com.example.invsys

import android.app.Application
import com.example.invsys.data.InventoryDatabase

class InventoryApplication : Application() {
    val database: InventoryDatabase by lazy {
        InventoryDatabase.getDatabase(this)
    }
}
