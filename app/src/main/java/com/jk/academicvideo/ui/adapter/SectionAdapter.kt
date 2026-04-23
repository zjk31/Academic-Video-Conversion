package com.jk.academicvideo.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jk.academicvideo.data.model.VideoSection
import com.jk.academicvideo.databinding.ItemSectionBinding

/**
 * 章节脉络列表适配器
 */
class SectionAdapter(
    private val onSectionClick: (VideoSection, Int) -> Unit
) : ListAdapter<VideoSection, SectionAdapter.SectionViewHolder>(SectionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SectionViewHolder {
        val binding = ItemSectionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SectionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SectionViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class SectionViewHolder(
        private val binding: ItemSectionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onSectionClick(getItem(position), position)
                }
            }
        }

        fun bind(section: VideoSection, position: Int) {
            // 章节序号
            binding.sectionIndex.text = (position + 1).toString()

            // 章节标题
            binding.sectionTitle.text = section.title

            // 时间范围
            val startTimeStr = formatTime(section.startTime)
            val endTimeStr = formatTime(section.endTime)
            binding.sectionTime.text = "$startTimeStr → $endTimeStr"

            // 内容摘要
            if (!section.content.isNullOrBlank()) {
                binding.sectionContent.visibility = View.VISIBLE
                binding.sectionContent.text = section.content
            } else {
                binding.sectionContent.visibility = View.GONE
            }
        }

        /**
         * 将秒数格式化为 mm:ss 或 hh:mm:ss
         */
        private fun formatTime(seconds: Float): String {
            val totalSeconds = seconds.toInt()
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val secs = totalSeconds % 60

            return if (hours > 0) {
                String.format("%d:%02d:%02d", hours, minutes, secs)
            } else {
                String.format("%02d:%02d", minutes, secs)
            }
        }
    }

    class SectionDiffCallback : DiffUtil.ItemCallback<VideoSection>() {
        override fun areItemsTheSame(oldItem: VideoSection, newItem: VideoSection): Boolean {
            return oldItem.startTime == newItem.startTime
        }

        override fun areContentsTheSame(oldItem: VideoSection, newItem: VideoSection): Boolean {
            return oldItem == newItem
        }
    }
}
