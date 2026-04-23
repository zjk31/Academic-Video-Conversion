package com.jk.academicvideo.ui.video

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jk.academicvideo.data.model.TranscriptSegment
import com.jk.academicvideo.databinding.ItemTranscriptBinding

/**
 * 字幕/文稿适配器
 */
class TranscriptAdapter(
    private val onSegmentClick: (TranscriptSegment) -> Unit
) : ListAdapter<TranscriptSegment, TranscriptAdapter.TranscriptViewHolder>(TranscriptDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TranscriptViewHolder {
        val binding = ItemTranscriptBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TranscriptViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TranscriptViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TranscriptViewHolder(
        private val binding: ItemTranscriptBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(segment: TranscriptSegment) {
            binding.apply {
                startTimeText.text = formatTime(segment.startTime)
                endTimeText.text = "→ ${formatTime(segment.endTime)}"
                contentText.text = segment.text

                root.setOnClickListener { onSegmentClick(segment) }
            }
        }

        private fun formatTime(seconds: Float): String {
            val mins = (seconds / 60).toInt()
            val secs = (seconds % 60).toInt()
            return String.format("%02d:%02d", mins, secs)
        }
    }

    class TranscriptDiffCallback : DiffUtil.ItemCallback<TranscriptSegment>() {
        override fun areItemsTheSame(oldItem: TranscriptSegment, newItem: TranscriptSegment): Boolean {
            return oldItem.startTime == newItem.startTime && oldItem.text == newItem.text
        }

        override fun areContentsTheSame(oldItem: TranscriptSegment, newItem: TranscriptSegment): Boolean {
            return oldItem == newItem
        }
    }
}
