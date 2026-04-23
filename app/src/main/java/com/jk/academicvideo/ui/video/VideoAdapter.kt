package com.jk.academicvideo.ui.video

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jk.academicvideo.data.model.VideoItem
import com.jk.academicvideo.databinding.ItemVideoBinding

/**
 * 视频列表适配器
 */
class VideoAdapter(
    private val onVideoClick: (VideoItem) -> Unit,
    private val onVideoDelete: ((VideoItem) -> Unit)? = null,
    private val onVideoLongClick: ((VideoItem) -> Unit)? = null
) : ListAdapter<VideoItem, VideoAdapter.VideoViewHolder>(VideoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VideoViewHolder(
        private val binding: ItemVideoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(video: VideoItem) {
            binding.apply {
                title.text = video.title ?: "未命名视频"
                date.text = video.createdAt.substringBefore("T")
                duration.text = "-"  // 后端未返回时长
                statusBadge.text = when (video.status) {
                    "completed" -> "已完成"
                    "processing" -> "处理中"
                    "pending" -> "待处理"
                    "failed" -> "失败"
                    else -> video.status
                }

                root.setOnClickListener { onVideoClick(video) }
                root.setOnLongClickListener {
                    onVideoLongClick?.invoke(video)
                    true
                }

                // 删除按钮点击
                btnDelete.setOnClickListener {
                    onVideoDelete?.invoke(video)
                }
            }
        }
    }

    class VideoDiffCallback : DiffUtil.ItemCallback<VideoItem>() {
        override fun areItemsTheSame(oldItem: VideoItem, newItem: VideoItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: VideoItem, newItem: VideoItem): Boolean {
            return oldItem == newItem
        }
    }
}
