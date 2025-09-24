package com.example.yamanturkoz.marketinventorytrackingapp.ui.adapter

import android.app.AlertDialog
import android.content.Context
import android.media.MediaPlayer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.yamanturkoz.marketinventorytrackingapp.R
import com.example.yamanturkoz.marketinventorytrackingapp.db.MarketRoomDatabase
import com.example.yamanturkoz.marketinventorytrackingapp.db.Product
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.concurrent.thread

class ProductAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var productList = emptyList<Product>()
    private val productDao = MarketRoomDatabase.getDatabase(context).getDao()

    interface RecyclerAdapterInterface {
        fun deleteProduct(product: Product)
    }

    lateinit var recyclerAdapterInterface: RecyclerAdapterInterface

    init {
        recyclerAdapterInterface = context as RecyclerAdapterInterface
    }

    companion object {
        private const val VIEW_TYPE_EXPIRED = 0
        private const val VIEW_TYPE_NORMAL = 1
    }

    fun setData(items: List<Product>) {
        productList = items
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        val product = productList[position]
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val expDate = LocalDate.parse(product.expirationDate, formatter)
        return if (expDate.isBefore(LocalDate.now())) VIEW_TYPE_EXPIRED else VIEW_TYPE_NORMAL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(context)
        return if (viewType == VIEW_TYPE_EXPIRED) {
            val view = inflater.inflate(R.layout.item_product_expired, parent, false)
            ExpiredViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_product_normal, parent, false)
            NormalViewHolder(view)
        }
    }

    override fun getItemCount(): Int = productList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val product = productList[position]

        val showDialog = {
            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_product_details, null)
            val dialog = AlertDialog.Builder(context)
                .setView(dialogView)
                .create()

            dialogView.findViewById<TextView>(R.id.tvDialogProductId).text = "ID: ${product.id}"
            dialogView.findViewById<TextView>(R.id.tvDialogProductName).text = "Name: ${product.name}"
            dialogView.findViewById<TextView>(R.id.tvDialogProductQuantity).text = "Quantity: ${product.quantity}"
            dialogView.findViewById<TextView>(R.id.tvDialogProductPrice).text = "Price: ${product.price}"
            dialogView.findViewById<TextView>(R.id.tvDialogProductExpiry).text = "Expiry: ${product.expirationDate}"

            dialogView.findViewById<Button>(R.id.btnDialogClose).setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        if (holder is ExpiredViewHolder) {
            holder.bind(product, showDialog) {
                recyclerAdapterInterface.deleteProduct(product)
            }
        } else if (holder is NormalViewHolder) {
            holder.bind(product, showDialog) {
                recyclerAdapterInterface.deleteProduct(product)
            }
        }
    }

    class ExpiredViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tvProductName)
        private val expiration: TextView = itemView.findViewById(R.id.tvExpiration)
        private val lowStock: TextView = itemView.findViewById(R.id.tvLowStock)
        private val deleteBtn: ImageView = itemView.findViewById(R.id.ivDeleteProduct)

        fun bind(product: Product, onClick: () -> Unit, onDelete: () -> Unit) {
            name.text = "Expired: ${product.name}"
            expiration.text = "Expired on: ${product.expirationDate}"
            lowStock.visibility = if (product.quantity < 10) View.VISIBLE else View.GONE

            itemView.setOnClickListener {
                val mediaPlayer = MediaPlayer.create(itemView.context, R.raw.expired_alert)
                mediaPlayer?.start()
                mediaPlayer?.setOnCompletionListener {
                    it.release()
                }
                onClick()
            }
            deleteBtn.setOnClickListener { onDelete() }
        }
    }

    class NormalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.tvProductName)
        private val expiration: TextView = itemView.findViewById(R.id.tvExpiration)
        private val lowStock: TextView = itemView.findViewById(R.id.tvLowStock)
        private val deleteBtn: ImageView = itemView.findViewById(R.id.ivDeleteProduct)

        fun bind(product: Product, onClick: () -> Unit, onDelete: () -> Unit) {
            name.text = product.name
            expiration.text = "Expires on: ${product.expirationDate}"
            lowStock.visibility = if (product.quantity < 10) View.VISIBLE else View.GONE

            itemView.setOnClickListener { onClick() }
            deleteBtn.setOnClickListener { onDelete() }
        }
    }

    fun getProductAt(position: Int): Product {
        return productList[position]
    }

}

