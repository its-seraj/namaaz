package com.namaaz.app

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namaaz.app.databinding.ItemPrayerBinding
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.core.content.ContextCompat
import com.namaaz.app.data.RakaatData

data class PrayerItem(
    val name: String, 
    val timeMillis: Long, 
    val rakaat: Int, 
    val isCurrent: Boolean,
    val rakaatDetails: List<String>,
    var isExpanded: Boolean = false
)

class PrayerAdapter(private val items: List<PrayerItem>) :
    RecyclerView.Adapter<PrayerAdapter.PrayerViewHolder>() {

    class PrayerViewHolder(val binding: ItemPrayerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrayerViewHolder {
        val binding = ItemPrayerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PrayerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PrayerViewHolder, position: Int) {
        val item = items[position]
        holder.binding.nameText.text = item.name
        holder.binding.rakaatText.text = holder.itemView.context.getString(R.string.rakaat_format, item.rakaat)
        
        val localTime = Instant.ofEpochMilli(item.timeMillis).atZone(ZoneId.systemDefault()).toLocalTime()
        holder.binding.timeText.text = localTime.format(DateTimeFormatter.ofPattern("HH:mm"))

        if (item.isCurrent) {
            holder.binding.cardView.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.highlight_bg))
        } else {
            holder.binding.cardView.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.card_bg))
        }

        holder.binding.cardView.setOnClickListener {
            item.isExpanded = !item.isExpanded
            notifyItemChanged(position)
        }

        if (item.isExpanded) {
            holder.binding.detailsLayout.visibility = android.view.View.VISIBLE
            holder.binding.detailsLayout.removeAllViews()
            for (detail in item.rakaatDetails) {
                val textView = android.widget.TextView(holder.itemView.context)
                textView.text = "• $detail"
                textView.textSize = 12f
                textView.typeface = android.graphics.Typeface.MONOSPACE
                textView.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.text_secondary))
                textView.setPadding(0, 8, 0, 8)
                holder.binding.detailsLayout.addView(textView)
            }
        } else {
            holder.binding.detailsLayout.visibility = android.view.View.GONE
        }
    }

    override fun getItemCount() = items.size
}
