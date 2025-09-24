package com.example.yamanturkoz.marketinventorytrackingapp

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.yamanturkoz.marketinventorytrackingapp.databinding.ActivityDisplayBinding
import com.example.yamanturkoz.marketinventorytrackingapp.db.MarketViewModel
import com.example.yamanturkoz.marketinventorytrackingapp.db.Product
import com.example.yamanturkoz.marketinventorytrackingapp.ui.adapter.ProductAdapter

class DisplayActivity : AppCompatActivity(), ProductAdapter.RecyclerAdapterInterface {

    private lateinit var binding: ActivityDisplayBinding
    private lateinit var viewModel: MarketViewModel
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDisplayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ProductAdapter(this)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        viewModel = ViewModelProvider(this)[MarketViewModel::class.java]

        viewModel.allProducts.observe(this) { products ->
            adapter.setData(products)
        }

        binding.fabAddProduct.setOnClickListener {
            val intent = Intent(this, AddEditProductActivity::class.java)
            startActivity(intent)
        }

        binding.buttonback.setOnClickListener {
            finish()
        }
        // 🧹 Add swipe-to-delete here
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false // We don't handle move
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val product = adapter.getProductAt(position)

                val mediaPlayer = MediaPlayer.create(this@DisplayActivity, R.raw.swipe_delete)
                mediaPlayer?.start()
                mediaPlayer?.setOnCompletionListener {
                    it.release()
                }

                deleteProduct(product)
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)

    }

    override fun deleteProduct(product: Product) {
        // Database deletion via ViewModel
        viewModel.deleteProduct(product)
        Toast.makeText(this, "${product.name} deleted", Toast.LENGTH_SHORT).show()
    }



}
