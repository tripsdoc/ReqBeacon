package com.tripsdoc.reqbeacon

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.tripsdoc.reqbeacon.adapter.MainListAdapter
import com.tripsdoc.reqbeacon.data.db.AppDatabase
import com.tripsdoc.reqbeacon.databinding.ActivityMainBinding
import com.tripsdoc.reqbeacon.repository.ApiRepository
import com.tripsdoc.reqbeacon.ui.ListActivity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: ApiRepository
    private lateinit var mainListAdapter: MainListAdapter

    private var foregroundCheckerJob: Job? = null

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {

        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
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

        requestNotificationPermissionIfNeeded()

        val db = AppDatabase.getInstance(applicationContext)
        repository = ApiRepository(db.apiDao())

        mainListAdapter = MainListAdapter(this, repository) {}

        binding.detailBtn.setOnClickListener {
            val intent = Intent(this, ListActivity::class.java)
            startActivity(intent)
        }

        startFiveMinuteForegroundChecker()

        configureRecyclerView()

        observeApis()
    }

    private fun getLatestHistory() {
        lifecycleScope.launch {
            val history = repository.getLatestHistory()
            if (history.isEmpty()) {
                binding.nothingText.visibility = View.VISIBLE
                binding.historyList.visibility = View.GONE
            } else {
                binding.nothingText.visibility = View.GONE
                binding.historyList.visibility = View.VISIBLE
                mainListAdapter.setData(history)
            }
        }
    }

    private fun configureRecyclerView() {
        val linearLayoutManager = LinearLayoutManager(this)
        linearLayoutManager.orientation = LinearLayoutManager.VERTICAL
        binding.historyList.apply {
            layoutManager = linearLayoutManager
            adapter = mainListAdapter
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun observeApis() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.observerAllApis().collectLatest { apis ->
                    val data1 = apis.getOrNull(0)
                    val data2 = apis.getOrNull(1)
                    val data3 = apis.getOrNull(2)
                    val data4 = apis.getOrNull(3)

                    binding.layoutStatus1.visibility = if (data1 != null) View.VISIBLE else View.INVISIBLE
                    binding.layoutStatus2.visibility = if (data2 != null) View.VISIBLE else View.INVISIBLE
                    binding.layoutStatus3.visibility = if (data3 != null) View.VISIBLE else View.INVISIBLE
                    binding.layoutStatus4.visibility = if (data4 != null) View.VISIBLE else View.INVISIBLE

                    binding.apiTitle1.text = data1?.name
                    binding.apiTitle2.text = data2?.name
                    binding.apiTitle3.text = data3?.name
                    binding.apiTitle4.text = data4?.name

                    binding.viewStatus1.setBackgroundResource(setStatus(data1?.lastStatus))
                    binding.viewStatus2.setBackgroundResource(setStatus(data2?.lastStatus))
                    binding.viewStatus3.setBackgroundResource(setStatus(data3?.lastStatus))
                    binding.viewStatus4.setBackgroundResource(setStatus(data4?.lastStatus))

                    binding.url1.text = data1?.url
                    binding.url2.text = data2?.url
                    binding.url3.text = data3?.url
                    binding.url4.text = data4?.url
                }
            }
        }
    }

    private fun setStatus(status: String?): Int {
        return when (status) {
            "UP" -> {
                R.drawable.bg_status_green
            }
            "REDIRECT" -> {
                R.drawable.bg_status_green
            }
            "UNAUTHORIZED" -> {
                R.drawable.bg_status_yellow
            }
            "CLIENT_ERROR" -> {
                R.drawable.bg_status_yellow
            }
            "DOWN" -> {
                R.drawable.bg_status_red
            }
            else -> {
                R.drawable.bg_status_red
            }
        }
    }

    private fun startFiveMinuteForegroundChecker() {
        foregroundCheckerJob?.cancel()

        foregroundCheckerJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    repository.checkAllApis(maxConcurrent = 5)

                    delay(5 * 60 * 1000)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getLatestHistory()
    }
}