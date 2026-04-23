package com.jk.academicvideo.ui.video

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.core.widget.addTextChangedListener
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayout
import com.jk.academicvideo.R
import com.jk.academicvideo.data.model.Result
import com.jk.academicvideo.databinding.FragmentUploadVideoBinding
import com.jk.academicvideo.di.NetworkModule
import com.jk.academicvideo.util.Logger
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

/**
 * 上传视频页面
 * 支持两种上传方式：链接上传、本地上传
 */
class UploadVideoFragment : Fragment() {

    private val TAG = "Upload"

    private var _binding: FragmentUploadVideoBinding? = null
    private val binding get() = _binding!!

    // 当前上传模式：0 = 链接上传，1 = 本地上传
    private var currentMode = 0

    // 选中的本地文件
    private var selectedFile: File? = null
    private var selectedFileUri: Uri? = null

    // 是否正在上传
    private var isUploading = false

    init {
        Logger.d(TAG, "UploadVideoFragment 创建")
    }

    // 文件选择器
    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Logger.d(TAG, "文件选择器返回: resultCode=${result.resultCode}")
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedFileUri = uri
                handleSelectedFile(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Logger.d(TAG, "onCreateView")
        _binding = FragmentUploadVideoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Logger.d(TAG, "onViewCreated")
        super.onViewCreated(view, savedInstanceState)
        setupWindowInsets()
        setupTabLayout()
        setupListeners()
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

    private fun setupTabLayout() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        currentMode = 0
                        showUrlUploadMode()
                    }
                    1 -> {
                        currentMode = 1
                        showLocalUploadMode()
                    }
                }
                updateUploadButton()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun showUrlUploadMode() {
        binding.urlUploadContainer.visibility = View.VISIBLE
        binding.localUploadContainer.visibility = View.GONE
    }

    private fun showLocalUploadMode() {
        binding.urlUploadContainer.visibility = View.GONE
        binding.localUploadContainer.visibility = View.VISIBLE
    }

    private fun setupListeners() {
        // URL 输入框文本变化监听
        binding.urlInput.addTextChangedListener {
            updateUploadButton()
        }

        // 文件选择卡片点击
        binding.fileSelectCard.setOnClickListener {
            Logger.d(TAG, "点击了文件选择卡片")
            openFilePicker()
        }

        // 清除文件按钮
        binding.btnClearFile.setOnClickListener {
            clearSelectedFile()
        }

        // 上传按钮
        binding.btnUpload.setOnClickListener {
            Logger.d(TAG, "点击了上传按钮, currentMode=$currentMode")
            if (currentMode == 0) {
                uploadViaUrl()
            } else {
                uploadLocalFile()
            }
        }

        // 返回按钮
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "video/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        Logger.d(TAG, "打开文件选择器")
        filePickerLauncher.launch(Intent.createChooser(intent, "选择视频文件"))
    }

    private fun handleSelectedFile(uri: Uri) {
        try {
            Logger.d(TAG, "处理选择的文件: $uri")
            // 获取文件名
            val fileName = getFileName(uri)
            binding.fileNameText.text = fileName
            binding.fileInfoText.text = "已选择: $fileName"

            // 保存文件到临时位置
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val tempFile = File(requireContext().cacheDir, fileName)
            FileOutputStream(tempFile).use { output ->
                inputStream?.copyTo(output)
            }
            selectedFile = tempFile
            Logger.d(TAG, "文件保存到: ${tempFile.absolutePath}, 大小: ${tempFile.length()}")

            // 显示选中文件信息
            binding.selectedFileInfo.visibility = View.VISIBLE
            binding.selectedFileName.text = fileName

            updateUploadButton()
        } catch (e: Exception) {
            Logger.e(TAG, "选择文件失败", e)
            Toast.makeText(requireContext(), "选择文件失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "video.mp4"
        requireContext().contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    private fun clearSelectedFile() {
        selectedFile?.delete()
        selectedFile = null
        selectedFileUri = null
        binding.fileNameText.text = "点击选择视频文件"
        binding.fileInfoText.text = "支持 mp4, avi, mov, mkv"
        binding.selectedFileInfo.visibility = View.GONE
        updateUploadButton()
    }

    private fun updateUploadButton() {
        binding.btnUpload.isEnabled = when (currentMode) {
            0 -> {
                // 链接模式：需要 URL
                !binding.urlInput.text.isNullOrBlank() && !isUploading
            }
            1 -> {
                // 本地模式：需要选择文件
                selectedFile != null && !isUploading
            }
            else -> false
        }
    }

    private fun uploadViaUrl() {
        val url = binding.urlInput.text?.toString()?.trim()
        if (url.isNullOrBlank()) {
            Toast.makeText(requireContext(), "请输入视频链接", Toast.LENGTH_SHORT).show()
            return
        }

        // 简单验证 URL
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            Toast.makeText(requireContext(), "请输入有效的链接", Toast.LENGTH_SHORT).show()
            return
        }

        val title = binding.titleInput.text?.toString()?.trim()

        Toast.makeText(requireContext(), "准备提交视频...", Toast.LENGTH_SHORT).show()
        Logger.d(TAG, "=== 提交视频链接 ===")
        Logger.d(TAG, "URL: $url")
        Logger.d(TAG, "Title: $title")

        startUploading()
        lifecycleScope.launch {
            Logger.d(TAG, "调用 submitVideoUrl...")
            Toast.makeText(requireContext(), "正在调用API...", Toast.LENGTH_SHORT).show()
            when (val result = NetworkModule.videoRepository.submitVideoUrl(url, title)) {
                is Result.Success -> {
                    Logger.d(TAG, "提交成功: $result")
                    Toast.makeText(requireContext(), "提交成功! 视频正在处理中...", Toast.LENGTH_SHORT).show()
                    // 返回前设置返回结果，让列表刷新
                    findNavController().previousBackStackEntry?.savedStateHandle?.set("need_refresh", true)
                    findNavController().popBackStack()
                }
                is Result.Error -> {
                    Logger.e(TAG, "提交失败: code=${result.code}, message=${result.message}")
                    stopUploading()
                    // 用弹窗显示完整错误信息
                    AlertDialog.Builder(requireContext())
                        .setTitle("提交失败")
                        .setMessage("错误码: ${result.code}\n\n详细信息:\n${result.message}")
                        .setPositiveButton("确定", null)
                        .show()
                }
                else -> {
                    Logger.w(TAG, "未知结果类型")
                    stopUploading()
                    Toast.makeText(requireContext(), "未知结果类型", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun uploadLocalFile() {
        val file = selectedFile
        if (file == null || !file.exists()) {
            Toast.makeText(requireContext(), "请选择视频文件", Toast.LENGTH_SHORT).show()
            return
        }

        val title = binding.titleInputLocal.text?.toString()?.trim()

        Logger.d(TAG, "=== 上传本地文件 ===")
        Logger.d(TAG, "文件路径: ${file.absolutePath}")
        Logger.d(TAG, "文件大小: ${file.length()} bytes")
        Logger.d(TAG, "文件名: ${file.name}")
        Logger.d(TAG, "标题: $title")

        startUploading()
        lifecycleScope.launch {
            Logger.d(TAG, "调用 uploadVideoFile...")
            when (val result = NetworkModule.videoRepository.uploadVideoFile(file, title)) {
                is Result.Success -> {
                    Logger.d(TAG, "上传成功: $result")
                    Toast.makeText(requireContext(), "上传成功！视频正在处理中...", Toast.LENGTH_LONG).show()
                    findNavController().popBackStack()
                }
                is Result.Error -> {
                    Logger.e(TAG, "上传失败: code=${result.code}, message=${result.message}")
                    stopUploading()
                    // 用弹窗显示完整错误信息
                    AlertDialog.Builder(requireContext())
                        .setTitle("上传失败")
                        .setMessage("错误码: ${result.code}\n\n详细信息:\n${result.message}")
                        .setPositiveButton("确定", null)
                        .show()
                }
                else -> {
                    Logger.w(TAG, "未知结果类型")
                    stopUploading()
                }
            }
        }
    }

    private fun startUploading() {
        isUploading = true
        binding.progressContainer.visibility = View.VISIBLE
        binding.btnUpload.isEnabled = false
        binding.btnUpload.text = "上传中..."
    }

    private fun stopUploading() {
        isUploading = false
        binding.progressContainer.visibility = View.GONE
        binding.btnUpload.isEnabled = true
        binding.btnUpload.text = "提交"
        updateUploadButton()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Logger.d(TAG, "onDestroyView")
        // 清理临时文件
        selectedFile?.delete()
        _binding = null
    }
}
