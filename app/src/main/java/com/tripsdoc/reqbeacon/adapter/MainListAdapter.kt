package com.tripsdoc.reqbeacon.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.tripsdoc.reqbeacon.data.db.ApiCheckHistoryEntity
import com.tripsdoc.reqbeacon.databinding.ItemHighlightBinding
import com.tripsdoc.reqbeacon.repository.ApiRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainListAdapter(
    val context: Context,
    val repository: ApiRepository,
    val onItemClick: (ApiCheckHistoryEntity) -> Unit
): RecyclerView.Adapter<MainListAdapter.ViewHolder>() {

    private val apiStatusList : ArrayList<ApiCheckHistoryEntity> = ArrayList()

    inner class ViewHolder(itemView: ItemHighlightBinding) : RecyclerView.ViewHolder(itemView.root) {
        var binding = itemView
        fun setView(position: Int) {
            val data = apiStatusList.getOrNull(position)
            if (data != null) {
                if (apiStatusList.size > 1) {
                    if (position == 0) {
                        binding.layoutTimelineCircle.visibility = View.VISIBLE
                        binding.layoutTimelineCircleTo.visibility = View.GONE
                        binding.timelineLine.visibility = View.VISIBLE
                        binding.timelineLineTo.visibility = View.GONE
                    } else {
                        binding.layoutTimelineCircle.visibility = View.GONE
                        binding.layoutTimelineCircleTo.visibility = View.VISIBLE
                        binding.timelineLine.visibility = View.GONE
                        binding.timelineLineTo.visibility = View.VISIBLE
                    }
                } else {
                    binding.layoutTimelineCircle.visibility = View.VISIBLE
                    binding.layoutTimelineCircleTo.visibility = View.GONE
                    binding.timelineLine.visibility = View.GONE
                    binding.timelineLineTo.visibility = View.GONE
                }

                binding.dateText.text = timestampToDate(data.checkedAt)
                binding.apiText.text = "${data.apiName} (${data.status})"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHighlightBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return apiStatusList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.setView(position)
    }

    fun setData(data: List<ApiCheckHistoryEntity>) {
        apiStatusList.clear()
        apiStatusList.addAll(data)
        notifyDataSetChanged()
    }

    fun timestampToDate(timestamp: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return formatter.format(Date(timestamp))
    }
}