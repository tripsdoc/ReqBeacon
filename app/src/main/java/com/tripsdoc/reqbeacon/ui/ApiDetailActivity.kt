package com.tripsdoc.reqbeacon.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.tripsdoc.reqbeacon.data.db.ApiEndpointEntity
import com.tripsdoc.reqbeacon.data.db.AppDatabase
import com.tripsdoc.reqbeacon.databinding.ActivityApiDetailBinding
import com.tripsdoc.reqbeacon.repository.ApiRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ApiDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityApiDetailBinding
    private lateinit var repository: ApiRepository
    private var apiId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityApiDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                view.paddingLeft,
                systemBars.top,
                view.paddingRight,
                systemBars.bottom
            )
            insets
        }

        val db = AppDatabase.getInstance(applicationContext)
        repository = ApiRepository(db.apiDao())

        binding.backBtn.setOnClickListener {
            onBackPressed()
        }

        apiId = intent.getIntExtra(EXTRA_API_ID, -1)
        if (apiId == -1) {
            finish()
            return
        }

        binding.editBtn.setOnClickListener {
            val intent = Intent(this, AddActivity::class.java)
            intent.putExtra(AddActivity.EXTRA_API_ID, apiId)
            startActivity(intent)
        }

        loadApi(apiId)
    }

    override fun onResume() {
        super.onResume()
        if (apiId != -1) {
            loadApi(apiId)
        }
    }

    private fun loadApi(apiId: Int) {
        lifecycleScope.launch {
            val api = repository.getApiById(apiId)
            if (api == null) {
                binding.detailText.text = "API not found"
            } else {
                showApi(api)
            }
        }
    }

    private fun showApi(api: ApiEndpointEntity) {
        binding.titleText.text = api.name
        binding.detailText.text = buildString {
            appendLine("ID")
            appendLine(api.id.toString())
            appendLine()
            appendLine("Name")
            appendLine(api.name)
            appendLine()
            appendLine("URL")
            appendLine(api.url)
            appendLine()
            appendLine("Method")
            appendLine(api.method)
            appendLine()
            appendLine("Headers JSON")
            appendLine(api.headersJson.orEmptyValue())
            appendLine()
            appendLine("Body JSON")
            appendLine(api.bodyJson.orEmptyValue())
            appendLine()
            appendLine("Active")
            appendLine(api.isActive.toString())
            appendLine()
            appendLine("Last Status")
            appendLine(api.lastStatus.orEmptyValue())
            appendLine()
            appendLine("Last Status Code")
            appendLine(api.lastStatusCode?.toString().orEmptyValue())
            appendLine()
            appendLine("Last Response Time")
            appendLine(api.lastResponseTimeMs?.let { "$it ms" }.orEmptyValue())
            appendLine()
            appendLine("Last Checked At")
            appendLine(api.lastCheckedAt?.let { formatDate(it) }.orEmptyValue())
            appendLine()
            appendLine("Last Error Message")
            appendLine(api.lastErrorMessage.orEmptyValue())
        }
    }

    private fun formatDate(timestamp: Long): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date(timestamp))
    }

    private fun String?.orEmptyValue(): String {
        return if (this.isNullOrBlank()) "-" else this
    }

    companion object {
        const val EXTRA_API_ID = "extra_api_id"
    }
}
