package com.jk.academicvideo.ui.learning

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jk.academicvideo.R
import com.jk.academicvideo.data.model.LearningRecord
import com.jk.academicvideo.databinding.ItemLearningRecordBinding

/**
 * 学习记录适配器
 */
class LearningRecordAdapter(
    private val onRecordClick: (LearningRecord) -> Unit,
    private val onMoreClick: (LearningRecord) -> Unit  // 更多操作回调
) : ListAdapter<LearningRecord, LearningRecordAdapter.RecordViewHolder>(RecordDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val binding = ItemLearningRecordBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecordViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RecordViewHolder(
        private val binding: ItemLearningRecordBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(record: LearningRecord) {
            binding.apply {
                // 显示视频标题，如果没有则显示默认文本
                videoIdText.text = record.title ?: "未命名视频"
                progressText.text = "${record.progress.toInt()}%"
                progressBar.progress = record.progress.toInt()

                // 显示学习时长
                val timeText = formatLearningTime(record.currentTime)
                currentTimeText.text = "学习时长: $timeText"
                watchCountText.text = "观看次数: ${record.watchCount}"
                lastAccessedText.text = "上次学习: ${formatDate(record.lastAccessed)}"

                // 根据完成状态设置图标
                val statusIcon = if (record.completed) {
                    R.drawable.ic_completed
                } else {
                    R.drawable.ic_in_progress
                }
                statusIconImage.setImageResource(statusIcon)

                // 完成状态颜色
                if (record.completed) {
                    progressBar.progressTintList = ContextCompat.getColorStateList(
                        root.context, R.color.green_500
                    )
                } else {
                    progressBar.progressTintList = ContextCompat.getColorStateList(
                        root.context, R.color.blue_500
                    )
                }

                // 点击记录进入详情
                root.setOnClickListener { onRecordClick(record) }

                // 更多操作按钮
                moreButton.setOnClickListener { onMoreClick(record) }
            }
        }

        private fun formatTime(seconds: Float): String {
            val mins = (seconds / 60).toInt()
            val secs = (seconds % 60).toInt()
            return String.format("%02d:%02d", mins, secs)
        }

        /**
         * 格式化学习时长
         */
        private fun formatLearningTime(seconds: Float): String {
            return when {
                seconds < 60 -> "${seconds.toInt()}秒"
                seconds < 3600 -> "${(seconds / 60).toInt()}分钟"
                else -> "${(seconds / 3600).toInt()}小时${((seconds % 3600) / 60).toInt()}分钟"
            }
        }

        private fun formatDate(dateString: String): String {
            // 简化日期显示，只显示日期部分
            return dateString.substringBefore("T").replace("-", "/")
        }
    }

    class RecordDiffCallback : DiffUtil.ItemCallback<LearningRecord>() {
        override fun areItemsTheSame(oldItem: LearningRecord, newItem: LearningRecord): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LearningRecord, newItem: LearningRecord): Boolean {
            return oldItem == newItem
        }
    }
}
