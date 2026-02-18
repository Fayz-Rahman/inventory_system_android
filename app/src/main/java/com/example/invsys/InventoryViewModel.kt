package com.example.invsys

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.invsys.data.Customer
import com.example.invsys.data.CustomerDao
import com.example.invsys.data.InventoryDatabase
import com.example.invsys.data.Item
import com.example.invsys.data.ItemDao
import com.example.invsys.data.Sale
import com.example.invsys.data.SaleDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

data class AnalyticsSnapshot(
    val dailyRevenue: Double = 0.0,
    val weeklyRevenue: Double = 0.0,
    val monthlyRevenue: Double = 0.0
)

class InventoryViewModel(
    private val itemDao: ItemDao,
    private val customerDao: CustomerDao,
    private val saleDao: SaleDao
) : ViewModel() {

    val allItems: Flow<List<Item>> = itemDao.getAllItems()
    val allCustomers: Flow<List<Customer>> = customerDao.getAllCustomers()

    private val analyticsStartOfDay = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
    private val analyticsStartOfWeek = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
    private val analyticsStartOfMonth = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30)

    val analyticsSnapshot = combine(
        saleDao.getRevenueSince(analyticsStartOfDay),
        saleDao.getRevenueSince(analyticsStartOfWeek),
        saleDao.getRevenueSince(analyticsStartOfMonth)
    ) { daily, weekly, monthly ->
        AnalyticsSnapshot(dailyRevenue = daily, weeklyRevenue = weekly, monthlyRevenue = monthly)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsSnapshot())

    fun addNewItem(name: String, price: Double, quantity: Double, unit: String, currency: String) {
        val newItem = Item(
            name = name,
            price = price,
            quantity = quantity,
            unit = unit,
            currency = currency
        )
        insertItem(newItem)
    }

    private fun insertItem(item: Item) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                itemDao.insert(item)
            }
        }
    }

    fun updateItem(item: Item) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                itemDao.update(item)
            }
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                itemDao.delete(item)
            }
        }
    }

    fun addCustomer(name: String, email: String?, phone: String?, notes: String?) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return
        val customer = Customer(
            name = trimmedName,
            email = email?.trim()?.takeIf { it.isNotEmpty() },
            phone = phone?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() }
        )
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                customerDao.insert(customer)
            }
        }
    }

    fun sellItem(item: Item, quantity: Double, customerId: Int?) {
        if (quantity <= 0 || quantity > item.quantity) return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val updatedItem = item.copy(quantity = item.quantity - quantity)
                itemDao.update(updatedItem)

                val sale = Sale(
                    itemId = item.id,
                    customerId = customerId,
                    quantity = quantity,
                    totalAmount = item.price * quantity,
                    timestamp = System.currentTimeMillis()
                )
                saleDao.insert(sale)
            }
        }
    }
}

class InventoryViewModelFactory(private val database: InventoryDatabase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InventoryViewModel(
                database.itemDao(),
                database.customerDao(),
                database.saleDao()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
