package com.example.smartagri2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter : ListAdapter<Crop, HistoryAdapter.CropViewHolder>(CropsComparator()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CropViewHolder {
        return CropViewHolder.create(parent)
    }

    override fun onBindViewHolder(holder: CropViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current)
    }

    class CropViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val diseaseTextView: TextView = itemView.findViewById(R.id.diseaseTextView)
        private val suggestionTextView: TextView = itemView.findViewById(R.id.suggestionTextView)
        private val timestampTextView: TextView = itemView.findViewById(R.id.timestampTextView)

        fun bind(crop: Crop) {
            diseaseTextView.text = crop.disease
            suggestionTextView.text = crop.suggestion
            timestampTextView.text = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(crop.timestamp))
        }

        companion object {
            fun create(parent: ViewGroup): CropViewHolder {
                val view: View = LayoutInflater.from(parent.context)
                    .inflate(R.layout.history_item, parent, false)
                return CropViewHolder(view)
            }
        }
    }

    class CropsComparator : DiffUtil.ItemCallback<Crop>() {
        override fun areItemsTheSame(oldItem: Crop, newItem: Crop): Boolean {
            return oldItem === newItem
        }

        override fun areContentsTheSame(oldItem: Crop, newItem: Crop): Boolean {
            return oldItem.id == newItem.id
        }
    }
}