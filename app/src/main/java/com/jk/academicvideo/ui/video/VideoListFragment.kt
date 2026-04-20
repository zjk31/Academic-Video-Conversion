package com.jk.academicvideo.ui.video

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.jk.academicvideo.databinding.FragmentVideoListBinding
import com.jk.academicvideo.di.NetworkModule

/**
 * 视频列表页面
 */
class VideoListFragment : Fragment() {

    private var _binding: FragmentVideoListBinding? = null
    private val binding get() = _binding!!

    private lateinit var videoAdapter: VideoAdapter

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
        setupRecyclerView()
        setupListeners()
        loadVideos()
    }

    private fun setupRecyclerView() {
        videoAdapter = VideoAdapter { video ->
            // 点击视频跳转到详情
            val action = VideoListFragmentDirections.actionVideoListToVideoDetail(video.id)
            findNavController().navigate(action)
        }
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = videoAdapter
        }
    }

    private fun setupListeners() {
        binding.fabUpload.setOnClickListener {
            val action = VideoListFragmentDirections.actionVideoListToUpload()
            findNavController().navigate(action)
        }
    }

    private fun loadVideos() {
        // TODO: 加载视频列表
        binding.progressBar.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
