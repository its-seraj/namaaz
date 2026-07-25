package com.namaaz.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.namaaz.app.databinding.ItemAyahBinding
import com.namaaz.app.network.AyahData

class AyahAdapter(
    private val onPreviousClicked: () -> Unit,
    private val onNextClicked: () -> Unit
) : RecyclerView.Adapter<AyahAdapter.AyahViewHolder>() {

    private var ayahData: AyahData? = null
    private var isLoading: Boolean = true
    private var currentNumber: Int = 1

    fun updateData(data: AyahData?) {
        ayahData = data
        if (data != null) {
            currentNumber = data.number
        }
        isLoading = false
        notifyItemChanged(0)
    }

    fun setLoading() {
        isLoading = true
        notifyItemChanged(0)
    }

    class AyahViewHolder(val binding: ItemAyahBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AyahViewHolder {
        val binding = ItemAyahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AyahViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AyahViewHolder, position: Int) {
        if (isLoading) {
            holder.binding.ayahProgressBar.visibility = View.VISIBLE
            holder.binding.ayahContentText.visibility = View.INVISIBLE
            holder.binding.ayahTitleText.text = "Loading Ayah..."
            holder.binding.btnPrevious.isEnabled = false
            holder.binding.btnNext.isEnabled = false
        } else {
            holder.binding.ayahProgressBar.visibility = View.GONE
            holder.binding.ayahContentText.visibility = View.VISIBLE
            
            val data = ayahData
            if (data != null) {
                holder.binding.ayahTitleText.text = "${data.surahName} (Ayah ${data.numberInSurah})"
                holder.binding.ayahContentText.text = data.text
            } else {
                holder.binding.ayahTitleText.text = "Error"
                holder.binding.ayahContentText.text = "Could not fetch Ayah."
            }

            holder.binding.btnPrevious.isEnabled = currentNumber > 1
            holder.binding.btnNext.isEnabled = currentNumber < 6236
        }

        holder.binding.btnPrevious.setOnClickListener { onPreviousClicked() }
        holder.binding.btnNext.setOnClickListener { onNextClicked() }
    }

    override fun getItemCount(): Int = 1
}
