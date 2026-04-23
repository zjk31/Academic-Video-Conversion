package com.jk.academicvideo.ui.profile

import android.content.Intent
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
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.jk.academicvideo.AcademicVideoApplication
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.data.model.UserInfo
import com.jk.academicvideo.databinding.FragmentProfileBinding
import com.jk.academicvideo.di.NetworkModule
import kotlinx.coroutines.launch

/**
 * 个人中心页面
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private var userInfo: UserInfo? = null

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

        setupWindowInsets()
        setupUI()
        setupListeners()
        loadUserInfo()
    }

    /**
     * B站风格：让内容避开状态栏
     */
    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.updatePadding(top = insets.top)
            windowInsets
        }
    }

    private fun setupUI() {
        // 显示本地存储的用户名
        val username = AcademicVideoApplication.tokenManager.getUsername()
        binding.usernameText.text = username ?: "未登录"
        binding.emailText.text = "加载中..."
    }

    private fun setupListeners() {
        // 退出登录
        binding.btnLogout.setOnClickListener {
            logout()
        }

        // 刷新用户信息
        binding.btnRefresh.setOnClickListener {
            loadUserInfo()
        }

        // 学习记录快捷入口
        binding.cardLearningRecords.setOnClickListener {
            // 跳转到学习记录页面（底部导航）
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(com.jk.academicvideo.R.id.bottom_navigation)
            bottomNav.selectedItemId = com.jk.academicvideo.R.id.learningFragment
        }

        // 设置
        binding.cardSettings.setOnClickListener {
            Toast.makeText(requireContext(), "设置功能开发中", Toast.LENGTH_SHORT).show()
        }

        // 关于
        binding.cardAbout.setOnClickListener {
            showAboutDialog()
        }

        // 帮助与反馈
        binding.cardHelp.setOnClickListener {
            Toast.makeText(requireContext(), "帮助功能开发中", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadUserInfo() {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            when (val result = NetworkModule.authRepository.getCurrentUser()) {
                is Result.Success -> {
                    userInfo = result.data
                    updateUserInfoUI(result.data)
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), "获取用户信息失败: ${result.message}", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun updateUserInfoUI(user: UserInfo) {
        binding.usernameText.text = user.username
        binding.emailText.text = user.email
        binding.userIdText.text = "ID: ${user.id}"
    }

    private fun logout() {
        // 清除登录状态
        AcademicVideoApplication.tokenManager.clear()

        Toast.makeText(requireContext(), "已退出登录", Toast.LENGTH_SHORT).show()

        // 跳转到登录页面
        findNavController().navigate(ProfileFragmentDirections.actionProfileToLogin())
    }

    private fun showAboutDialog() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("关于")
            .setMessage("学术视频学习工具\n\n基于语音摘要的Android学习应用\n\n版本: 1.0.0")
            .setPositiveButton("确定", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // 每次返回页面时刷新用户信息
        loadUserInfo()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
