package com.tripsdoc.reqbeacon.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.tripsdoc.reqbeacon.R
import com.tripsdoc.reqbeacon.data.db.ApiEndpointEntity
import com.tripsdoc.reqbeacon.data.db.AppDatabase
import com.tripsdoc.reqbeacon.databinding.ActivityAddBinding
import com.tripsdoc.reqbeacon.repository.ApiRepository
import kotlinx.coroutines.launch

class AddActivity: AppCompatActivity() {

    private lateinit var binding: ActivityAddBinding
    private lateinit var repository: ApiRepository
    private var selectedItem = "GET"
    private var editingApi: ApiEndpointEntity? = null
    private var apiId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddBinding.inflate(layoutInflater)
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
        apiId = intent.getIntExtra(EXTRA_API_ID, -1)

        configureSpinner()
        configureMode()

        binding.addBtn.setOnClickListener {
            saveData()
        }

        binding.backBtn.setOnClickListener {
            onBackPressed()
        }
    }

    private fun configureSpinner() {
        val methodList = listOf("GET", "POST", "PUT", "DELETE", "PATCH", "HEAD")
        val adapter = ArrayAdapter(this, R.layout.item_dropdown_method, methodList)
        binding.autoCompleteTextView.setAdapter(adapter)
        binding.autoCompleteTextView.setText(selectedItem, false)

        binding.autoCompleteTextView.setOnItemClickListener { parent, view, position, id ->
            selectedItem = parent.getItemAtPosition(position).toString()
        }
    }

    private fun configureMode() {
        if (apiId == -1) {
            binding.titleText.text = "Add API"
            binding.addText.text = "Save"
            return
        }

        binding.titleText.text = "Edit API"
        binding.addText.text = "Update"
        binding.addBtn.isEnabled = false

        lifecycleScope.launch {
            val api = repository.getApiById(apiId)
            if (api == null) {
                finish()
            } else {
                editingApi = api
                fillForm(api)
                binding.addBtn.isEnabled = true
            }
        }
    }

    private fun fillForm(api: ApiEndpointEntity) {
        selectedItem = api.method
        binding.nameEDT.setText(api.name)
        binding.urlEDT.setText(api.url)
        binding.autoCompleteTextView.setText(api.method, false)
        binding.headersJsonEDT.setText(api.headersJson.orEmpty())
        binding.bodyJsonEDT.setText(api.bodyJson.orEmpty())
    }

    private fun saveData() {
        val name = binding.nameEDT.text.toString()
        val url = binding.urlEDT.text.toString()
        val method = selectedItem
        val headersJson = binding.headersJsonEDT.text?.toString()?.takeIf { it.isNotBlank() }
        val bodyJson = binding.bodyJsonEDT.text?.toString()?.takeIf { it.isNotBlank() }

        if (name.isEmpty()) {
            binding.nameEDT.error = "Name is required"
            return
        }

        if (url.isEmpty()) {
            binding.urlEDT.error = "URL is required"
            return
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            binding.urlEDT.error = "URL must start with http:// or https://"
            return
        }

        lifecycleScope.launch {
            val currentApi = editingApi
            if (currentApi == null) {
                if (apiId != -1) {
                    return@launch
                }

                repository.insertApi(
                    ApiEndpointEntity(
                        name = name,
                        url = url,
                        method = method,
                        headersJson = headersJson,
                        bodyJson = bodyJson
                    )
                )
            } else {
                repository.updateApi(
                    currentApi.copy(
                        name = name,
                        url = url,
                        method = method,
                        headersJson = headersJson,
                        bodyJson = bodyJson
                    )
                )
            }

            finish()
        }
    }

    companion object {
        const val EXTRA_API_ID = "api_id"
    }
}
