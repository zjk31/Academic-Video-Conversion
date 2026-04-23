package com.jk.academicvideo

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("TEST", "========== MainActivity onCreate ==========")

        // 启用 edge-to-edge（内容延伸到系统栏下方）
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_main)

        setupNavigation()
        setupWindowInsets()
        checkLoginStatus()
    }

    private fun setupNavigation() {
        bottomNavigation = findViewById(R.id.bottom_navigation)
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // 设置底部导航与导航控制器关联
        bottomNavigation.setupWithNavController(navController)

        // 监听导航变化，控制底部导航显示
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.loginFragment, R.id.registerFragment, R.id.videoDetailFragment -> {
                    // 登录页和视频详情页隐藏底部导航（全屏播放体验）
                    bottomNavigation.visibility = View.GONE
                }
                else -> {
                    // 其他页面显示底部导航
                    bottomNavigation.visibility = View.VISIBLE
                }
            }
        }
    }

    /**
     * B站风格：处理窗口插入，让底部导航不被导航栏遮挡
     */
    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(bottom = insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun checkLoginStatus() {
        // 使用 post 确保视图完全创建后再执行导航
        findViewById<android.view.View>(android.R.id.content).post {
            if (!::navController.isInitialized) return@post

            val token = AcademicVideoApplication.tokenManager.getToken()
            if (token != null) {
                // 已登录，跳转到主页面（视频列表）
                navController.navigate(R.id.action_login_to_videoList)
            }
            // 未登录则保持在 loginFragment（startDestination）
        }
    }

    /**
     * 获取导航控制器
     */
    fun getNavController(): NavController = navController

    /**
     * 显示/隐藏底部导航
     */
    fun setBottomNavigationVisible(visible: Boolean) {
        bottomNavigation.visibility = if (visible) View.VISIBLE else View.GONE
    }
}