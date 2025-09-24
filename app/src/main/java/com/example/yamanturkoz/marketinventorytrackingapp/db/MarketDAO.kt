package com.example.yamanturkoz.marketinventorytrackingapp.db

import androidx.lifecycle.LiveData
import androidx.room.*

import com.example.yamanturkoz.marketinventorytrackingapp.util.Constants

import kotlinx.coroutines.flow.Flow

@Dao
interface MarketDAO {


        @Insert(onConflict = OnConflictStrategy.REPLACE)
         fun insertProduct(product: Product)

        @Update
         fun updateProduct(product: Product)

        @Delete
         fun deleteProduct(product: Product)

        @Query("SELECT * FROM ${Constants.TABLENAME} ORDER BY name COLLATE NOCASE ASC")
        fun getAllProducts(): LiveData<List<Product>>


    @Query("DELETE FROM ${Constants.TABLENAME}")
    fun deleteAllProducts()

    @Query("SELECT COUNT(*) FROM ${Constants.TABLENAME}")
    suspend fun getProductCount(): Int

    @Query("SELECT * FROM ${Constants.TABLENAME} WHERE id =:id")
    fun getProductById(id: Int): Product

    @Query("SELECT * FROM ${Constants.TABLENAME} WHERE name LIKE :name")
    fun getProductsByName(name: String): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAllProducts(movies: ArrayList<Product>) {
        movies.forEach {
            insertProduct(it)
        }
    }

    @Query("SELECT * FROM ${Constants.TABLENAME}")
    fun getAllProductsForNotification(): List<Product>
}