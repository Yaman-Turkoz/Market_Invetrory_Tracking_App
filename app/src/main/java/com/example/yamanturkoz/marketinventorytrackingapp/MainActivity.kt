package com.example.yamanturkoz.marketinventorytrackingapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.yamanturkoz.marketinventorytrackingapp.backgroundService.LowStockAlertService
import com.example.yamanturkoz.marketinventorytrackingapp.databinding.ActivityMainBinding
import com.example.yamanturkoz.marketinventorytrackingapp.db.MarketViewModel
import com.example.yamanturkoz.marketinventorytrackingapp.ui.adapter.ProductAdapter
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var marketViewModel: MarketViewModel

    lateinit var binding:ActivityMainBinding
    lateinit var workManager: WorkManager
    lateinit var workRequest: OneTimeWorkRequest

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        marketViewModel = ViewModelProvider(this).get(MarketViewModel::class.java)

        marketViewModel.allProducts.observe(this) { products ->
            if (products.isEmpty()) {
                marketViewModel.fetchAndStoreProductsIfNeeded()
            }
        }


        binding.btnGoToDisplay.setOnClickListener {
            startActivity(Intent(this, DisplayActivity::class.java))
        }

        binding.btnPutToShelf.setOnClickListener {
            startActivity(Intent(this, PutToShelfActivity::class.java))
        }


        workRequest = OneTimeWorkRequestBuilder<LowStockAlertService>().build()
        WorkManager.getInstance(this).enqueue(workRequest)

        val periodicRequest = PeriodicWorkRequestBuilder<LowStockAlertService>(5, TimeUnit.SECONDS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("low_stock_check", ExistingPeriodicWorkPolicy.KEEP, periodicRequest)

    }
}

