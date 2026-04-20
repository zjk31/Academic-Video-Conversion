package com.jk.academicvideo.ui.knowledge

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.jk.academicvideo.databinding.FragmentKnowledgeGraphBinding

/**
 * 知识图谱页面
 */
class KnowledgeGraphFragment : Fragment() {

    private var _binding: FragmentKnowledgeGraphBinding? = null
    private val binding get() = _binding!!
    private val args: KnowledgeGraphFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKnowledgeGraphBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val videoId = args.videoId
        // TODO: 加载知识图谱
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
