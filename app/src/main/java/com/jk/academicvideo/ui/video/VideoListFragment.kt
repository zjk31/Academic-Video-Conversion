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
import androidx.recyclerview.widget.GridLayoutManager
import com.jk.academicvideo.AcademicVideoApplication
import com.jk.academicvideo.R
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.VideoItem
import com.jk.academicvideo.databinding.FragmentVideoListBinding
import com.jk.academicvideo.di.NetworkModule
import com.jk.academicvideo.util.Logger
import kotlinx.coroutines.launch

/**
 * 视频列表页面
 */
class VideoListFragment : Fragment() {

    private val TAG = "VideoList"
    
    private var _binding: FragmentVideoListBinding? = null
    private val binding get() = _binding!!

    private lateinit var videoAdapter: VideoAdapter
    private var currentPage = 1
    private val pageSize = 20
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideoListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupWindowInsets()
        setupRecyclerView()
        setupListeners()
        setupSwipeRefresh()
        
        // 检查登录状态后再加载视频
        if (AcademicVideoApplication.tokenManager.isLoggedIn()) {
            loadVideos()
        } else {
            binding.progressBar.visibility = View.GONE
            binding.emptyView.visibility = View.VISIBLE
            binding.emptyView.findViewById<android.widget.TextView>(
                requireView().context.resources.getIdentifier("textView", "id",
                    requireContext().packageName)
            )?.text = "请先登录"
        }
        
        // 监听返回结果，需要刷新列表
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>("need_refresh")
            ?.observe(viewLifecycleOwner) { needRefresh ->
                if (needRefresh == true) {
                    currentPage = 1
                    loadVideos()
                    // 清除标记
                    findNavController().currentBackStackEntry?.savedStateHandle?.set("need_refresh", false)
                }
            }
    }

    /**
     * B站风格：让内容区域避开状态栏
     */
    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.swipeRefreshLayout) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.updatePadding(top = insets.top)
            windowInsets
        }
    }

    private fun setupRecyclerView() {
        videoAdapter = VideoAdapter(
            onVideoClick = { video -> onVideoClick(video) },
            onVideoDelete = { video -> showDeleteDialog(video) },
            onVideoLongClick = { video -> showDeleteDialog(video) }
        )
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = videoAdapter
        }
    }
    
    private fun showDeleteDialog(video: VideoItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除视频")
            .setMessage("确定要删除视频「${video.title ?: "未命名"}」吗？此操作不可恢复。")
            .setPositiveButton("删除") { _, _ ->
                deleteVideo(video)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun deleteVideo(video: VideoItem) {
        Logger.d(TAG, "删除视频: ${video.id}")
        lifecycleScope.launch {
            when (val result = NetworkModule.videoRepository.deleteVideo(video.id)) {
                is Result.Success -> {
                    Toast.makeText(requireContext(), "删除成功", Toast.LENGTH_SHORT).show()
                    // 刷新列表
                    currentPage = 1
                    loadVideos()
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), "删除失败: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun setupListeners() {
        binding.btnUpload.setOnClickListener {
            val action = VideoListFragmentDirections.actionVideoListToUpload()
            findNavController().navigate(action)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            currentPage = 1
            loadVideos()
        }
    }

    private fun onVideoClick(video: VideoItem) {
        when (video.status) {
            "completed" -> {
                val action = VideoListFragmentDirections.actionVideoListToVideoDetail(video.id)
                findNavController().navigate(action)
            }
            "processing" -> {
                Toast.makeText(requireContext(), "视频正在处理中，请稍后再试", Toast.LENGTH_SHORT).show()
            }
            "pending" -> {
                Toast.makeText(requireContext(), "视频等待处理中", Toast.LENGTH_SHORT).show()
            }
            else -> {
                Toast.makeText(requireContext(), "视频状态异常", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadVideos() {
        if (isLoading) return
        isLoading = true

        if (currentPage == 1) {
            binding.progressBar.visibility = View.VISIBLE
        }
        binding.emptyView.visibility = View.GONE

        Logger.d(TAG, "=== 加载视频列表 ===")
        Logger.d(TAG, "page=$currentPage, size=$pageSize")

        lifecycleScope.launch {
            when (val result = NetworkModule.videoRepository.getVideoList(currentPage, pageSize)) {
                is Result.Success -> {
                    val videos = result.data
                    Logger.d(TAG, "获取到视频数: ${videos.size}")
                    Logger.d(TAG, "视频列表: $videos")
                    
                    Toast.makeText(requireContext(), "获取到 ${videos.size} 个视频", Toast.LENGTH_SHORT).show()
                    
                    if (currentPage == 1) {
                        videoAdapter.submitList(videos)
                    } else {
                        val currentList = videoAdapter.currentList.toMutableList()
                        currentList.addAll(videos)
                        videoAdapter.submitList(currentList)
                    }
                    
                    currentPage++
                    
                    // 显示空视图
                    if (videoAdapter.currentList.isEmpty()) {
                        _binding?.emptyView?.visibility = View.VISIBLE
                    }
                }
                is Result.Error -> {
                    Logger.e(TAG, "加载失败: code=${result.code}, message=${result.message}")
                    // 处理 401 未授权错误
                    if (result.code == 401) {
                        Toast.makeText(
                            requireContext(),
                            "登录已过期，请重新登录",
                            Toast.LENGTH_SHORT
                        ).show()
                        // 清除 token 并跳转登录
                        AcademicVideoApplication.tokenManager.clear()
                        findNavController().navigate(R.id.loginFragment)
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "加载失败: code=${result.code}, msg=${result.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    // 显示空视图
                    _binding?.emptyView?.visibility = View.VISIBLE
                }
                else -> {
                    Logger.w(TAG, "未知结果类型")
                }
            }
            
            _binding?.progressBar?.visibility = View.GONE
            _binding?.swipeRefreshLayout?.isRefreshing = false
            isLoading = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
