package com.jk.academicvideo.ui.video

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jk.academicvideo.databinding.DialogAddNoteBinding

/**
 * 添加笔记对话框
 */
class AddNoteDialogFragment : DialogFragment() {

    private var _binding: DialogAddNoteBinding? = null
    private val binding get() = _binding!!

    private var currentTimestamp: Float = 0f
    private var onConfirm: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            currentTimestamp = it.getFloat(ARG_TIMESTAMP, 0f)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.timestampText.text = "时间点: ${formatTime(currentTimestamp)}"

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        binding.btnConfirm.setOnClickListener {
            val content = binding.noteInput.text.toString().trim()
            if (content.isNotEmpty()) {
                onConfirm?.invoke(content)
                dismiss()
            } else {
                binding.noteInput.error = "请输入笔记内容"
            }
        }
    }

    fun setOnConfirmListener(listener: (String) -> Unit) {
        onConfirm = listener
    }

    private fun formatTime(seconds: Float): String {
        val mins = (seconds / 60).toInt()
        val secs = (seconds % 60).toInt()
        return String.format("%02d:%02d", mins, secs)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_TIMESTAMP = "timestamp"

        fun newInstance(timestamp: Float, onConfirm: (String) -> Unit): AddNoteDialogFragment {
            return AddNoteDialogFragment().apply {
                arguments = Bundle().apply {
                    putFloat(ARG_TIMESTAMP, timestamp)
                }
                setOnConfirmListener(onConfirm)
            }
        }
    }
}
