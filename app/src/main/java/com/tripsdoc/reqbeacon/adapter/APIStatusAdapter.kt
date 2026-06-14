@file:Suppress("NotifyDataSetChanged")
package com.tripsdoc.reqbeacon.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tripsdoc.reqbeacon.R
import com.tripsdoc.reqbeacon.data.db.ApiEndpointEntity
import com.tripsdoc.reqbeacon.databinding.ItemApiStatusBinding

class APIStatusAdapter(
    val context: Context,
    val onItemClick: (ApiEndpointEntity) -> Unit
) : RecyclerView.Adapter<APIStatusAdapter.ViewHolder>() {

    private val apiStatusList : ArrayList<ApiEndpointEntity> = ArrayList()

    inner class ViewHolder(itemView: ItemApiStatusBinding) : RecyclerView.ViewHolder(itemView.root) {
        var binding = itemView
        fun setView(position: Int) {
            val data = apiStatusList[position]
            binding.nameText.text = data.name
            binding.icStatus.setImageResource(setIcon(data.method))
            binding.viewStatus.setBackgroundResource(setStatus(data.lastStatus))
            binding.root.setOnClickListener {
                onItemClick(data)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemApiStatusBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return apiStatusList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setView(position)
    }

    fun setData(data: List<ApiEndpointEntity>) {
        apiStatusList.clear()
        apiStatusList.addAll(data)
        notifyDataSetChanged()
    }

    fun clearData() {
        apiStatusList.clear()
        notifyDataSetChanged()
    }

    fun getItem(position: Int): ApiEndpointEntity {
        return apiStatusList[position]
    }

    private fun setIcon(method: String): Int {
        return when (method) {
            "GET" -> {
                R.drawable.ic_method_get
            }
            "POST" -> {
                R.drawable.ic_method_post
            }
            "PUT" -> {
                R.drawable.ic_method_put
            }
            "DELETE" -> {
                R.drawable.ic_method_delete
            }
            else -> {
                R.drawable.ic_method_get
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
}
