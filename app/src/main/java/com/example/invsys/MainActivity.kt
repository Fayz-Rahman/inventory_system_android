package com.example.invsys

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.invsys.databinding.ActivityMainBinding
import com.example.invsys.ui.CustomersFragment
import com.example.invsys.ui.SellFragment
import com.example.invsys.ui.StockFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentMenuItemId: Int = DEFAULT_NAV_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentMenuItemId = savedInstanceState?.getInt(KEY_SELECTED_NAV_ID) ?: DEFAULT_NAV_ID

        if (savedInstanceState == null) {
            navigateTo(currentMenuItemId)
        }

        binding.bottomNavigation.selectedItemId = currentMenuItemId
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (item.itemId != currentMenuItemId) {
                navigateTo(item.itemId)
            }
            true
        }
    }

    private fun navigateTo(menuItemId: Int) {
        val fragment = when (menuItemId) {
            R.id.nav_stock -> StockFragment()
            R.id.nav_sell -> SellFragment()
            R.id.nav_customers -> CustomersFragment()
            else -> throw IllegalArgumentException("Unknown menu item $menuItemId")
        }

        supportFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragment_container, fragment)
            .commit()

        currentMenuItemId = menuItemId
    }

    fun openCustomersTab() {
        if (currentMenuItemId == R.id.nav_customers) return
        binding.bottomNavigation.selectedItemId = R.id.nav_customers
        navigateTo(R.id.nav_customers)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SELECTED_NAV_ID, currentMenuItemId)
    }

    companion object {
        private const val KEY_SELECTED_NAV_ID = "selected_nav_item"
        private val DEFAULT_NAV_ID = R.id.nav_stock
    }
}
