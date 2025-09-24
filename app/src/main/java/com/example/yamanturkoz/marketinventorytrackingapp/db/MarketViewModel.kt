package com.example.yamanturkoz.marketinventorytrackingapp.db

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.yamanturkoz.marketinventorytrackingapp.MainActivity
import com.example.yamanturkoz.marketinventorytrackingapp.json.ApiClient
import com.example.yamanturkoz.marketinventorytrackingapp.json.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MarketViewModel(application: Application) : AndroidViewModel(application) {
    val allProducts: LiveData<List<Product>>
    private val prodDAO: MarketDAO


    init {
        prodDAO = MarketRoomDatabase.getDatabase(application).getDao()
        allProducts = prodDAO.getAllProducts()
    }

     fun fetchAndStoreProductsIfNeeded() {
        val apiService = ApiClient.getClient().create(ApiService::class.java)
        val call = apiService.getMovies()

        call.enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                if (response.isSuccessful) {
                    val products = response.body()
                    if (!products.isNullOrEmpty()) {
                        insertAll(products)
                    }
                }
            }

            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                //Toast.makeText(MainActivity, "Failed to fetch from JSONKeeper", Toast.LENGTH_SHORT).show()
            }
        })
    }



    fun insertProduct(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            prodDAO.insertProduct(product)
        }
    }

    fun insertAll(movies: List<Product>) {
        viewModelScope.launch(Dispatchers.IO) {
            movies.forEach {
                prodDAO.insertProduct(it)
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            prodDAO.deleteProduct(product)
        }
    }

    fun deleteAllProducts() {
        viewModelScope.launch(Dispatchers.IO) {
            prodDAO.deleteAllProducts()
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            prodDAO.updateProduct(product)

        }
    }

    fun searchProduct(searchKey: String): LiveData<List<Product>> {
        return prodDAO.getProductsByName(searchKey).asLiveData()
    }
}