package com.jk.academicvideo.ui.learning

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.jk.academicvideo.R
import com.jk.academicvideo.data.model.LearningRecord
import com.jk.academicvideo.databinding.FragmentLearningBinding
import com.jk.academicvideo.di.NetworkModule
import kotlinx.coroutines.launch

/**
 * 学习记录页面
 * 显示本地存储的学习历史 + 从视频观看记录推算统计
 */
class LearningFragment : Fragment() {

    private var _binding: FragmentLearningBinding? = null
    private val binding get() = _binding!!

    private lateinit var recordAdapter: LearningRecordAdapter
    private lateinit var learningStorage: LearningRecordStorage

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLearningBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        learningStorage = LearningRecordStorage(requireContext())
        setupWindowInsets()
        setupRecyclerView()
        setupSwipeRefresh()
        loadLearningRecords()
    }

    /**
     * B站风格：内容避开状态栏
     */
    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.swipeRefreshLayout) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.updatePadding(top = insets.top)
            windowInsets
        }
    }

    private fun setupRecyclerView() {
        recordAdapter = LearningRecordAdapter(
            onRecordClick = { record ->
                // 点击跳转到视频详情
                val action = LearningFragmentDirections.actionLearningToVideoDetail(record.videoId)
                Navigation.findNavController(binding.root).navigate(action)
            },
            onMoreClick = { record ->
                // 显示更多操作菜单
                showMoreMenu(record)
            }
        )
        binding.recordsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recordAdapter
        }
    }

    /**
     * 显示更多操作菜单
     */
    private fun showMoreMenu(record: LearningRecord) {
        val view = binding.recordsRecyclerView.findViewHolderForAdapterPosition(
            recordAdapter.currentList.indexOf(record)
        )?.itemView ?: return

        val popup = PopupMenu(requireContext(), view.findViewById(R.id.moreButton))
        popup.menuInflater.inflate(R.menu.menu_learning_record, popup.menu)

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_mark_complete -> {
                    markAsCompleted(record)
                    true
                }
                R.id.action_delete -> {
                    confirmDelete(record)
                    true
                }
                else -> false
            }
        }

        popup.show()
    }

    /**
     * 标记学习完成
     */
    private fun markAsCompleted(record: LearningRecord) {
        learningStorage.markAsCompleted(record.videoId)
        Toast.makeText(requireContext(), "已标记为完成", Toast.LENGTH_SHORT).show()
        loadLearningRecords()
    }

    /**
     * 确认删除学习记录
     */
    private fun confirmDelete(record: LearningRecord) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除学习记录")
            .setMessage("确定要删除「${record.title ?: "未命名视频"}」的学习记录吗？")
            .setPositiveButton("删除") { _, _ ->
                learningStorage.deleteRecord(record.videoId)
                Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show()
                loadLearningRecords()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadLearningRecords()
        }
    }

    private fun loadLearningRecords() {
        binding.progressBar.visibility = View.VISIBLE
        binding.emptyView.visibility = View.GONE

        // 从本地存储加载学习记录（结合笔记和视频观看历史）
        val localRecords = learningStorage.getAllRecords()
        val statistics = learningStorage.getStatistics()

        binding.apply {
            totalVideosText.text = statistics.totalVideos.toString()
            completedVideosText.text = statistics.completedVideos.toString()
            totalWatchTimeText.text = formatWatchTime(statistics.totalWatchTimeMinutes)
            learningStreakText.text = "${statistics.learningStreak}天"
            completionRateText.text = "${statistics.completionRate}%"

            val rate = statistics.completionRate
            completionProgress.progress = rate
        }

        if (localRecords.isEmpty()) {
            binding.emptyView.visibility = View.VISIBLE
            binding.recordsRecyclerView.visibility = View.GONE
            binding.completionProgress.visibility = View.GONE
        } else {
            binding.emptyView.visibility = View.GONE
            binding.recordsRecyclerView.visibility = View.VISIBLE
            binding.completionProgress.visibility = View.VISIBLE
            recordAdapter.submitList(localRecords)
        }

        binding.progressBar.visibility = View.GONE
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun formatWatchTime(minutes: Int): String {
        return when {
            minutes < 60 -> "${minutes}分钟"
            minutes < 1440 -> "${minutes / 60}h${minutes % 60}m"
            else -> "${minutes / 1440}天${(minutes % 1440) / 60}h"
        }
    }

    override fun onResume() {
        super.onResume()
        // 每次回到页面刷新学习记录（结合笔记数量）
        loadLearningRecords()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
