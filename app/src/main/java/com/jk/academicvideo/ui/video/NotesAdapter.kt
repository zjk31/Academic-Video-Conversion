package com.jk.academicvideo.ui.video

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jk.academicvideo.data.model.LearningNote
import com.jk.academicvideo.databinding.ItemNoteBinding

/**
 * 笔记列表适配器
 */
class NotesAdapter(
    private val onNoteClick: (LearningNote) -> Unit
) : ListAdapter<LearningNote, NotesAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(
        private val binding: ItemNoteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(note: LearningNote) {
            binding.apply {
                timestampText.text = formatTime(note.timestamp)
                contentText.text = note.content
                dateText.text = note.createdAt.substringBefore("T")

                root.setOnClickListener { onNoteClick(note) }
            }
        }

        private fun formatTime(seconds: Float): String {
            val mins = (seconds / 60).toInt()
            val secs = (seconds % 60).toInt()
            return String.format("%02d:%02d", mins, secs)
        }
    }

    class NoteDiffCallback : DiffUtil.ItemCallback<LearningNote>() {
        override fun areItemsTheSame(oldItem: LearningNote, newItem: LearningNote): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LearningNote, newItem: LearningNote): Boolean {
            return oldItem == newItem
        }
    }
}
