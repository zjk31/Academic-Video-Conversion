package com.jk.academicvideo.ui.video

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.jk.academicvideo.data.local.NoteStorage
import com.jk.academicvideo.data.model.Note
import com.jk.academicvideo.ui.learning.LearningRecordStorage
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.TranscriptMinute
import com.jk.academicvideo.data.model.VideoDetail
import com.jk.academicvideo.data.model.VideoSection
import com.jk.academicvideo.databinding.FragmentVideoDetailBinding
import com.jk.academicvideo.ui.adapter.SectionAdapter
import com.jk.academicvideo.di.NetworkModule
import kotlinx.coroutines.launch

/**
 * 视频详情页面
 * 标签页：摘要 / 文稿 / 笔记
 */
class VideoDetailFragment : Fragment() {

    private var _binding: FragmentVideoDetailBinding? = null
    private val binding get() = _binding!!
    private val args: VideoDetailFragmentArgs by navArgs()

    private lateinit var noteStorage: NoteStorage
    private lateinit var learningRecordStorage: LearningRecordStorage
    private lateinit var noteAdapter: NoteAdapter
    private lateinit var sectionAdapter: SectionAdapter

    private var currentVideoId: Int = -1
    private var currentVideoDetail: VideoDetail? = null

    // 学习时长计时
    private var learningStartTime: Long = 0L
    private var learningTimer: android.os.Handler? = null
    private var learningSeconds: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentVideoId = args.videoId
        noteStorage = NoteStorage(requireContext())
        learningRecordStorage = LearningRecordStorage(requireContext())

        setupWindowInsets()
        setupRecyclerViews()
        setupListeners()
        setupTabLayout()
        loadVideoDetail()
    }

    /**
     * B站风格：让 Toolbar 填充状态栏区域，保持沉浸式
     */
    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.updatePadding(top = insets.top)
            windowInsets
        }
    }

    private fun setupRecyclerViews() {
        // 笔记 RecyclerView
        noteAdapter = NoteAdapter { note -> showDeleteNoteDialog(note) }
        binding.notesRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = noteAdapter
        }

        // 文稿 RecyclerView - 预置LayoutManager
        binding.transcriptRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
        }

        // 章节 RecyclerView
        sectionAdapter = SectionAdapter { section, position ->
            // 点击章节：显示该章节的信息
            Toast.makeText(
                requireContext(),
                "第${position + 1}章: ${section.title}",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.sectionsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = sectionAdapter
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteVideoDialog()
        }

        // 修改标题按钮
        binding.btnEditTitle.setOnClickListener {
            showEditTitleDialog()
        }

        // 记笔记按钮
        binding.btnAddNote.setOnClickListener {
            showAddNoteDialog()
        }

        binding.btnGenerateSummary.visibility = View.GONE
    }

    /**
     * 修改标题对话框
     */
    private fun showEditTitleDialog() {
        val currentTitle = currentVideoDetail?.title ?: ""
        val dialogView = layoutInflater.inflate(
            com.jk.academicvideo.R.layout.dialog_edit_title, null
        )
        val titleInput = dialogView.findViewById<TextInputEditText>(com.jk.academicvideo.R.id.titleInput)
        titleInput.setText(currentTitle)
        titleInput.setSelection(currentTitle.length)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("修改标题")
            .setView(dialogView)
            .create()

        dialogView.findViewById<com.google.android.material.button.MaterialButton>(com.jk.academicvideo.R.id.btnCancel)
            .setOnClickListener { dialog.dismiss() }

        dialogView.findViewById<com.google.android.material.button.MaterialButton>(com.jk.academicvideo.R.id.btnConfirm)
            .setOnClickListener {
                val newTitle = titleInput.text?.toString()?.trim()
                if (newTitle.isNullOrEmpty()) {
                    titleInput.error = "标题不能为空"
                    return@setOnClickListener
                }
                dialog.dismiss()
                updateTitle(newTitle)
            }

        dialog.show()
    }

    /**
     * 发送修改标题请求
     */
    private fun updateTitle(newTitle: String) {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            when (val result = NetworkModule.videoRepository.updateVideoTitle(currentVideoId, newTitle)) {
                is Result.Success -> {
                    Toast.makeText(requireContext(), "标题修改成功", Toast.LENGTH_SHORT).show()
                    currentVideoDetail = result.data
                    binding.videoTitle.text = newTitle
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), "修改失败: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    /**
     * 删除视频确认对话框
     */
    private fun showDeleteVideoDialog() {
        val title = currentVideoDetail?.title ?: "此视频"
        AlertDialog.Builder(requireContext())
            .setTitle("删除视频")
            .setMessage("确定要删除「${title}」吗？此操作不可恢复。")
            .setPositiveButton("删除") { _, _ ->
                deleteVideo()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun deleteVideo() {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            when (val result = NetworkModule.videoRepository.deleteVideo(currentVideoId)) {
                is Result.Success -> {
                    Toast.makeText(requireContext(), "删除成功", Toast.LENGTH_SHORT).show()
                    // 通知列表页刷新
                    findNavController().previousBackStackEntry?.savedStateHandle?.set("need_refresh", true)
                    findNavController().popBackStack()
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), "删除失败: ${result.message}", Toast.LENGTH_SHORT).show()
                    binding.progressBar.visibility = View.GONE
                }
                else -> {
                    binding.progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun setupTabLayout() {
        // 默认显示摘要
        showSummaryTab()

        binding.tabLayout.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> showSummaryTab()
                    1 -> showSectionsTab()
                    2 -> showTranscriptTab()
                    3 -> showNotesTab()
                }
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })
    }

    private fun loadVideoDetail() {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            when (val result = NetworkModule.videoRepository.getVideoDetail(currentVideoId)) {
                is Result.Success -> {
                    currentVideoDetail = result.data
                    updateUI(result.data)
                    updateSummaryTab(result.data)
                    loadTranscript(result.data)
                    // 章节数据 - 直接从VideoDetail获取
                    result.data.sections?.let { sections ->
                        showSectionsList(sections)
                    }
                    // 自动创建/更新学习记录
                    createOrUpdateLearningRecord(result.data)
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), "加载失败: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun updateUI(video: VideoDetail) {
        binding.videoTitle.text = video.title ?: "未命名视频"
        binding.videoDescription.text = "视频处理状态: ${getStatusText(video.status)}"
        binding.videoInfo.text = "状态: ${getStatusText(video.status)} | ID: ${video.id}"
    }

    /**
     * 自动创建或更新学习记录
     * 注意：视频处理完成（status=="completed"）≠ 学习完成
     * 学习完成需要用户主动标记
     */
    private fun createOrUpdateLearningRecord(video: VideoDetail) {
        val title = video.title ?: "未命名视频"

        // 更新学习记录（如果不存在则创建）
        // completed=false：视频处理完成不代表学习完成
        // 进度基于笔记数量计算
        learningRecordStorage.updateRecord(
            videoId = video.id,
            title = title,
            progress = 0f,  // 进度由笔记数量决定
            completed = false  // 学习完成由用户主动标记
        )
    }

    // ==================== 摘要标签 ====================
    private fun updateSummaryTab(video: VideoDetail) {
        val summary = video.summary ?: "暂无摘要"
        binding.summaryText.text = summary

        // 关键词 Chips
        binding.keywordsChipGroup.removeAllViews()
        video.keywords?.forEach { keyword ->
            val chip = Chip(requireContext()).apply {
                text = keyword.term
                isClickable = false
                isCheckable = false
            }
            binding.keywordsChipGroup.addView(chip)
        }
    }

    // ==================== 文稿标签 ====================
    private fun loadTranscript(video: VideoDetail) {
        // 使用新的按分钟分段的文稿接口
        lifecycleScope.launch {
            when (val result = NetworkModule.videoRepository.getTranscriptByMinute(video.id)) {
                is Result.Success -> {
                    val minutes = parseMinutesResponse(result.data)
                    if (minutes.isNotEmpty()) {
                        val adapter = TranscriptMinuteAdapter { minute ->
                            // 点击时间点：可以跳转或滚动
                            Toast.makeText(
                                requireContext(),
                                "${minute.timeLabel} - 点击查看",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        binding.transcriptRecyclerView.adapter = adapter
                        adapter.submitList(minutes)
                    }
                }
                is Result.Error -> {
                    Toast.makeText(
                        requireContext(),
                        "文稿加载失败: ${result.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else -> {}
            }
        }
    }

    /**
     * 解析按分钟分段的文稿响应
     */
    private fun parseMinutesResponse(data: Map<String, Any>): List<TranscriptMinute> {
        val minutesList = data["minutes"] as? List<*>
            ?: return emptyList()

        return minutesList.mapNotNull { item ->
            try {
                val map = item as? Map<*, *> ?: return@mapNotNull null
                val jsonStr = Gson().toJson(map)
                Gson().fromJson(jsonStr, TranscriptMinute::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }

    // ==================== 章节标签 ====================
    private fun showSectionsTab() {
        binding.summaryContainer.visibility = View.GONE
        binding.sectionsContainer.visibility = View.VISIBLE
        binding.transcriptFrame.visibility = View.GONE
        binding.notesContainer.visibility = View.GONE

        // 章节数据已随视频详情加载
        currentVideoDetail?.sections?.let { sections ->
            showSectionsList(sections)
        }
    }

    private fun showSectionsList(sections: List<VideoSection>) {
        if (sections.isEmpty()) {
            binding.emptySectionsText.visibility = View.VISIBLE
            binding.sectionsRecyclerView.visibility = View.GONE
        } else {
            binding.emptySectionsText.visibility = View.GONE
            binding.sectionsRecyclerView.visibility = View.VISIBLE
            sectionAdapter.submitList(sections)
        }
    }

    // ==================== 笔记标签 ====================
    private fun showNotesTab() {
        binding.summaryContainer.visibility = View.GONE
        binding.sectionsContainer.visibility = View.GONE
        binding.transcriptFrame.visibility = View.GONE
        binding.notesContainer.visibility = View.VISIBLE

        loadNotes()
    }

    private fun loadNotes() {
        val notes = noteStorage.getNotesForVideo(currentVideoId)
        noteAdapter.submitList(notes)

        if (notes.isEmpty()) {
            binding.emptyNotesText.visibility = View.VISIBLE
            binding.notesRecyclerView.visibility = View.GONE
        } else {
            binding.emptyNotesText.visibility = View.GONE
            binding.notesRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun showAddNoteDialog() {
        val dialogView = layoutInflater.inflate(
            com.jk.academicvideo.R.layout.dialog_add_note, null
        )
        val noteInput = dialogView.findViewById<TextInputEditText>(com.jk.academicvideo.R.id.noteInput)
        val timestampText = dialogView.findViewById<android.widget.TextView>(com.jk.academicvideo.R.id.timestampText)
        timestampText.visibility = View.GONE  // 隐藏时间戳字段

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<com.google.android.material.button.MaterialButton>(com.jk.academicvideo.R.id.btnCancel)
            .setOnClickListener { dialog.dismiss() }

        dialogView.findViewById<com.google.android.material.button.MaterialButton>(com.jk.academicvideo.R.id.btnConfirm)
            .setOnClickListener {
                val content = noteInput.text?.toString()?.trim()
                if (content.isNullOrEmpty()) {
                    noteInput.error = "请输入笔记内容"
                    return@setOnClickListener
                }
                val note = Note(videoId = currentVideoId, content = content)
                noteStorage.addNote(note)
                Toast.makeText(requireContext(), "笔记已保存", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                loadNotes()
            }

        dialog.show()
    }

    private fun showDeleteNoteDialog(note: Note) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除笔记")
            .setMessage("确定要删除这条笔记吗？")
            .setPositiveButton("删除") { _, _ ->
                noteStorage.deleteNote(currentVideoId, note.id)
                Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show()
                loadNotes()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    // ==================== Tab 切换 ====================
    private fun showSummaryTab() {
        binding.summaryContainer.visibility = View.VISIBLE
        binding.sectionsContainer.visibility = View.GONE
        binding.transcriptFrame.visibility = View.GONE
        binding.notesContainer.visibility = View.GONE
    }

    private fun showTranscriptTab() {
        binding.summaryContainer.visibility = View.GONE
        binding.sectionsContainer.visibility = View.GONE
        binding.transcriptFrame.visibility = View.VISIBLE
        binding.notesContainer.visibility = View.GONE
    }

    private fun getStatusText(status: String): String {
        return when (status) {
            "completed" -> "已完成"
            "processing" -> "处理中"
            "pending" -> "待处理"
            "failed" -> "失败"
            else -> status
        }
    }

    // ==================== 学习时长计时 ====================

    /**
     * 开始学习计时
     */
    private fun startLearningTimer() {
        learningStartTime = System.currentTimeMillis()
        learningSeconds = 0

        learningTimer = android.os.Handler(android.os.Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                learningSeconds++
                // 每分钟更新一次学习记录
                if (learningSeconds % 60 == 0) {
                    saveLearningTime()
                }
                learningTimer?.postDelayed(this, 1000)
            }
        }
        learningTimer?.postDelayed(runnable, 1000)
    }

    /**
     * 停止学习计时并保存时长
     */
    private fun stopLearningTimer() {
        learningTimer?.removeCallbacksAndMessages(null)
        learningTimer = null
        saveLearningTime()
    }

    /**
     * 保存学习时长到记录
     */
    private fun saveLearningTime() {
        if (!::learningRecordStorage.isInitialized || learningSeconds < 5) return
        if (currentVideoId <= 0) return

        // 使用公开方法更新学习时长
        learningRecordStorage.updateLearningTime(currentVideoId, learningSeconds.toFloat())
        learningSeconds = 0
    }

    override fun onResume() {
        super.onResume()
        if (currentVideoId > 0) {
            startLearningTimer()
        }
    }

    override fun onPause() {
        super.onPause()
        stopLearningTimer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopLearningTimer()
        _binding = null
    }
}
