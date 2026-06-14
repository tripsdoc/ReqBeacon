package com.tripsdoc.reqbeacon.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tripsdoc.reqbeacon.adapter.APIStatusAdapter
import com.tripsdoc.reqbeacon.data.db.AppDatabase
import com.tripsdoc.reqbeacon.databinding.ActivityListBinding
import com.tripsdoc.reqbeacon.repository.ApiRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListBinding
    private lateinit var apiStatusAdapter: APIStatusAdapter
    private lateinit var repository: ApiRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                view.paddingLeft,
                systemBars.top,
                view.paddingRight,
                systemBars.bottom // Apply bottom padding
            )
            insets
        }

        val db = AppDatabase.getInstance(applicationContext)
        repository = ApiRepository(db.apiDao())

        apiStatusAdapter = APIStatusAdapter(this) { api ->
            val intent = Intent(this, ApiDetailActivity::class.java)
            intent.putExtra(ApiDetailActivity.EXTRA_API_ID, api.id)
            startActivity(intent)
        }

        binding.addBtn.setOnClickListener {
            val intent = Intent(this, AddActivity::class.java)
            startActivity(intent)
        }

        binding.backBtn.setOnClickListener {
            onBackPressed()
        }

        configureRecyclerView()
        configureSwipeToDelete()
        observeApis()
    }

    private fun configureRecyclerView() {
        val linearLayoutManger = LinearLayoutManager(this)
        linearLayoutManger.orientation = LinearLayoutManager.VERTICAL
        binding.apiList.apply {
            layoutManager = linearLayoutManger
            adapter = apiStatusAdapter
        }
    }

    private fun configureSwipeToDelete() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position == RecyclerView.NO_POSITION) {
                    return
                }

                val api = apiStatusAdapter.getItem(position)
                AlertDialog.Builder(this@ListActivity)
                    .setTitle("Delete API")
                    .setMessage("Delete ${api.name}?")
                    .setPositiveButton("Delete") { _, _ ->
                        lifecycleScope.launch {
                            repository.deleteApi(api)
                        }
                    }
                    .setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                        apiStatusAdapter.notifyItemChanged(position)
                    }
                    .setOnCancelListener {
                        apiStatusAdapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }

        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.apiList)
    }

    private fun observeApis() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.observerAllApis().collectLatest { apis ->
                    apiStatusAdapter.clearData()

                    if (apis.isNotEmpty()) {
                        apiStatusAdapter.setData(apis)
                    }
                }
            }
        }
    }
}
