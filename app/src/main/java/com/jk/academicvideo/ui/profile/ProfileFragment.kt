package com.jk.academicvideo.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.jk.academicvideo.AcademicVideoApplication
import com.jk.academicvideo.databinding.FragmentProfileBinding

/**
 * 个人中心页面
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 显示用户名
        binding.usernameText.text = AcademicVideoApplication.tokenManager.getUsername() ?: "未登录"
        
        // 退出登录
        binding.btnLogout.setOnClickListener {
            AcademicVideoApplication.tokenManager.clear()
            findNavController().navigate(ProfileFragmentDirections.actionProfileToLogin())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
