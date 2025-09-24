package com.example.yamanturkoz.marketinventorytrackingapp

import android.app.DatePickerDialog
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.yamanturkoz.marketinventorytrackingapp.databinding.ActivityAddEditProductBinding
import com.example.yamanturkoz.marketinventorytrackingapp.db.MarketRoomDatabase
import com.example.yamanturkoz.marketinventorytrackingapp.db.Product
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.etExpirationDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
                binding.etExpirationDate.setText(formattedDate)
            }, year, month, day)

            datePickerDialog.show()
        }

        binding.btnSave.setOnClickListener {
            val mediaPlayer = MediaPlayer.create(this, R.raw.save_product)
            mediaPlayer.start()
            mediaPlayer.setOnCompletionListener {
                it.release()
            }
            saveProduct()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun saveProduct() {
        val name = binding.etName.text.toString().trim()
        val quantityText = binding.etQuantity.text.toString()
        val priceText = binding.etPrice.text.toString()
        val expirationDate = binding.etExpirationDate.text.toString()

        if (name.isEmpty() || quantityText.isEmpty() || priceText.isEmpty() || expirationDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = quantityText.toIntOrNull()
        val price = priceText.toDoubleOrNull()

        if (quantity == null || price == null) {
            Toast.makeText(this, "Invalid quantity or price", Toast.LENGTH_SHORT).show()
            return
        }

        val isLowStock = quantity < 10
        val product = Product(
            name = name,
            quantity = quantity,
            price = price,
            expirationDate = expirationDate,
            isLowStock = isLowStock
        )

        val productDao = MarketRoomDatabase.getDatabase(this).getDao()
        CoroutineScope(Dispatchers.IO).launch {
            productDao.insertProduct(product)
            runOnUiThread {
                Toast.makeText(this@AddEditProductActivity, "Product saved", Toast.LENGTH_SHORT).show()
                finish() // go back to previous screen
            }
        }
    }
}
