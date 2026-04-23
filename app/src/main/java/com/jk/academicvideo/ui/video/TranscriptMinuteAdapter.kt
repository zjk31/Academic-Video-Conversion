package com.jk.academicvideo.ui.video

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jk.academicvideo.data.model.TranscriptMinute
import com.jk.academicvideo.databinding.ItemTranscriptMinuteBinding

/**
 * 按分钟分段的文稿适配器 - 时间轴UI
 */
class TranscriptMinuteAdapter(
    private val onMinuteClick: (TranscriptMinute) -> Unit
) : ListAdapter<TranscriptMinute, TranscriptMinuteAdapter.MinuteViewHolder>(MinuteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MinuteViewHolder {
        val binding = ItemTranscriptMinuteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MinuteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MinuteViewHolder, position: Int) {
        holder.bind(getItem(position), position, itemCount)
    }

    inner class MinuteViewHolder(
        private val binding: ItemTranscriptMinuteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(minute: TranscriptMinute, position: Int, total: Int) {
            binding.apply {
                // 时间标签（已设为空）
                timeLabel.text = minute.timeLabel

                // 文稿文本
                transcriptText.text = minute.text

                // 隐藏时间轴元素
                topLine.visibility = View.GONE
                timeDot.visibility = View.GONE
                bottomLine.visibility = View.GONE

                root.setOnClickListener { onMinuteClick(minute) }
            }
        }
    }

    class MinuteDiffCallback : DiffUtil.ItemCallback<TranscriptMinute>() {
        override fun areItemsTheSame(oldItem: TranscriptMinute, newItem: TranscriptMinute): Boolean {
            return oldItem.minute == newItem.minute
        }

        override fun areContentsTheSame(oldItem: TranscriptMinute, newItem: TranscriptMinute): Boolean {
            return oldItem == newItem
        }
    }
}
