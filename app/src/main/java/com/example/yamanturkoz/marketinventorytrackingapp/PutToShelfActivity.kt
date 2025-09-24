package com.example.yamanturkoz.marketinventorytrackingapp

import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.yamanturkoz.marketinventorytrackingapp.databinding.ActivityPutToShelfBinding
import com.example.yamanturkoz.marketinventorytrackingapp.db.MarketViewModel
import com.example.yamanturkoz.marketinventorytrackingapp.db.Product
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry

class PutToShelfActivity : AppCompatActivity() {
    private lateinit var marketViewModel: MarketViewModel
    private lateinit var productList: List<Product>
    private lateinit var selectedProduct: Product
    private lateinit var binding: ActivityPutToShelfBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPutToShelfBinding.inflate(layoutInflater)
        setContentView(binding.root)

        marketViewModel = ViewModelProvider(this).get(MarketViewModel::class.java)



        marketViewModel.allProducts.observe(this) { products ->
            productList = products
            val names = products.map { it.name }
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
            binding.spinnerProducts.adapter = adapter
        }

        binding.spinnerProducts.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                selectedProduct = productList[pos]
                updateBarChart()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        binding.buttonbck.setOnClickListener {
            finish()
        }

        binding.btnUpdateStock.setOnClickListener {
            val quantityToAdd = binding.editQuantity.text.toString().toIntOrNull()
            if (quantityToAdd != null && ::selectedProduct.isInitialized) {
                val updatedProduct = selectedProduct.copy(quantity = selectedProduct.quantity - quantityToAdd)

                if (quantityToAdd > selectedProduct.quantity) {
                    val mediaPlayer = MediaPlayer.create(this, R.raw.quantity_alert_stock)
                    mediaPlayer.start()
                    mediaPlayer.setOnCompletionListener {
                        it.release()
                    }
                    Toast.makeText(this, "Cannot put more items than available in stock.", Toast.LENGTH_SHORT).show()

                }
                else {
                    marketViewModel.updateProduct(updatedProduct)
                    val mediaPlayer = MediaPlayer.create(this, R.raw.succesful_stock)
                    mediaPlayer.start()
                    mediaPlayer.setOnCompletionListener {
                        it.release()
                    }
                    Toast.makeText(this, "Stock updated", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                Toast.makeText(this, "Enter valid quantity", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun updateBarChart() {
        if (!::selectedProduct.isInitialized || productList.isEmpty()) return

        val totalQuantity = productList.sumOf { it.quantity }
        val selectedQuantity = selectedProduct.quantity

        val barEntry = BarEntry(0f, floatArrayOf(selectedQuantity.toFloat(), (totalQuantity - selectedQuantity).toFloat()))
        val dataSet = BarDataSet(listOf(barEntry), "Inventory Overview")
        dataSet.colors = listOf(
            getColor(R.color.grey_400),
            getColor(R.color.grey_800)
        )
        dataSet.stackLabels = arrayOf("Selected Product", "Other Products")

        val barData = BarData(dataSet)
        barData.barWidth = 0.5f
        barData.setValueTextSize(16f)
        barData.setValueTextColor(getColor(R.color.white))

        binding.barChart.data = barData
        binding.barChart.setFitBars(true)
        binding.barChart.description.text = "Selected vs Total Stock"
        binding.barChart.animateY(1000)
        binding.barChart.invalidate()
        binding.barChart.xAxis.setDrawLabels(false)
    }
}
