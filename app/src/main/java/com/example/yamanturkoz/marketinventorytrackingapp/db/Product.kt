package com.example.yamanturkoz.marketinventorytrackingapp.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.yamanturkoz.marketinventorytrackingapp.util.Constants

@Entity(tableName = Constants.TABLENAME)
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    val price: Double,
    val expirationDate: String,
    val isLowStock: Boolean = false
) {

}