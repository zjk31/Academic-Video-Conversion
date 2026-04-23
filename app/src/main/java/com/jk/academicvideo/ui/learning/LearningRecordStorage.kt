package com.jk.academicvideo.ui.learning

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jk.academicvideo.data.local.NoteStorage
import com.jk.academicvideo.data.model.LearningRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 学习记录本地存储
 * 从笔记和视频观看历史中提取学习记录数据
 */
class LearningRecordStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val noteStorage = NoteStorage(context)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())

    /**
     * 获取所有学习记录
     * 结合本地笔记、视频观看历史生成
     */
    fun getAllRecords(): List<LearningRecord> {
        val json = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<LearningRecord>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 获取单个视频的学习记录
     */
    fun getRecordForVideo(videoId: Int): LearningRecord? {
        return getAllRecords().find { it.videoId == videoId }
    }

    /**
     * 更新视频学习记录（基于笔记创建时间或观看时间）
     * 注意：completed参数表示用户是否主动标记学习完成，不受视频处理状态影响
     */
    fun updateRecord(videoId: Int, title: String?, progress: Float = 0f, completed: Boolean = false) {
        val records = getAllRecords().toMutableList()
        val existing = records.indexOfFirst { it.videoId == videoId }

        val now = dateFormat.format(Date())
        val noteCount = noteStorage.getNotesForVideo(videoId).size

        // 计算实际进度：如果有笔记则增加进度
        val existingProgress = if (existing >= 0) records[existing].progress else progress
        val existingCompleted = if (existing >= 0) records[existing].completed else false
        val actualProgress: Float = if (noteCount > 0) {
            // 每次进入详情页如果有笔记就增加进度（但只增加一次，不累加多次）
            val noteBasedProgress = (noteCount * 5).toFloat()
            if (existing >= 0 && records[existing].progress < noteBasedProgress) {
                noteBasedProgress  // 首次计算笔记进度
            } else if (existing >= 0) {
                existingProgress  // 保持现有进度
            } else {
                noteBasedProgress  // 新记录直接用笔记数计算
            }
        } else {
            if (existing >= 0) existingProgress else progress
        }.coerceIn(0f, 100f)

        val newRecord = LearningRecord(
            id = if (existing >= 0) records[existing].id else (records.maxOfOrNull { it.id } ?: 0) + 1,
            videoId = videoId,
            title = title, // 保存视频标题
            userId = 1, // 默认用户
            progress = actualProgress,
            currentTime = 0f,
            // 学习完成 = 用户主动标记 或 进度达到100%
            completed = existingCompleted || completed || actualProgress >= 100f,
            lastAccessed = now,
            watchCount = if (existing >= 0) records[existing].watchCount + 1 else 1
        )

        if (existing >= 0) {
            records[existing] = newRecord
        } else {
            records.add(0, newRecord)
        }

        saveRecords(records)
    }

    /**
     * 标记学习完成（用户主动操作）
     */
    fun markAsCompleted(videoId: Int) {
        val records = getAllRecords().toMutableList()
        val existing = records.indexOfFirst { it.videoId == videoId }

        if (existing >= 0) {
            val now = dateFormat.format(Date())
            records[existing] = records[existing].copy(
                completed = true,
                progress = 100f,
                lastAccessed = now
            )
            saveRecords(records)
        }
    }

    /**
     * 删除视频学习记录
     */
    fun deleteRecord(videoId: Int) {
        val records = getAllRecords().filterNot { it.videoId == videoId }
        saveRecords(records)
    }

    /**
     * 获取用户学习统计
     * 完成率 = 所有学习记录的平均进度
     * 已完成数 = 用户主动标记为完成的视频数量
     */
    fun getStatistics(): LearningStatisticsData {
        val records = getAllRecords()
        val allNotes = noteStorage.getAllNotes()
        val totalNotes = allNotes.size
        val uniqueVideos = allNotes.map { it.videoId }.distinct().size

        val totalVideos = records.size.coerceAtLeast(uniqueVideos)
        val completedVideos = records.count { it.completed }

        // 完成率 = 所有视频的平均进度
        val avgProgress = if (records.isNotEmpty()) {
            records.map { it.progress }.average().toFloat()
        } else 0f
        val completionRate = avgProgress.toInt()

        // 观看时长 = 所有记录的学习时长总和（秒转分钟）
        val totalWatchTime = records.sumOf { (it.currentTime / 60).toInt() }
            .coerceAtLeast(records.sumOf {
                val baseMinutes = 5 // 每次进入详情页算5分钟学习
                val noteBonus = noteStorage.getNotesForVideo(it.videoId).size * 3 // 每个笔记算3分钟
                baseMinutes + noteBonus
            })

        val learningDays = calculateLearningStreak(records)

        return LearningStatisticsData(
            totalVideos = totalVideos,
            completedVideos = completedVideos,
            totalWatchTimeMinutes = totalWatchTime,
            masteredConcepts = totalNotes, // 以笔记数量作为掌握概念数
            learningStreak = learningDays,
            completionRate = completionRate
        )
    }

    /**
     * 计算连续学习天数
     */
    private fun calculateLearningStreak(records: List<LearningRecord>): Int {
        if (records.isEmpty()) return 0

        val dates = records
            .mapNotNull { parseDate(it.lastAccessed) }
            .distinct()
            .sortedDescending()

        if (dates.isEmpty()) return 0

        val today = Date()
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(today)

        var streak = 0
        var expected = todayStr

        for (date in dates) {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
            if (dateStr == expected) {
                streak++
                // 回退一天
                val cal = java.util.Calendar.getInstance()
                cal.time = date
                cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
                expected = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
            } else {
                break
            }
        }

        return streak.coerceAtLeast(1)
    }

    private fun parseDate(dateStr: String): Date? {
        return try {
            dateFormat.parse(dateStr)
        } catch (e: Exception) {
            null
        }
    }

    private fun saveRecords(records: List<LearningRecord>) {
        prefs.edit().putString(KEY_RECORDS, gson.toJson(records)).apply()
    }

    /**
     * 更新学习时长
     */
    fun updateLearningTime(videoId: Int, additionalSeconds: Float) {
        val records = getAllRecords().toMutableList()
        val existing = records.indexOfFirst { it.videoId == videoId }

        if (existing >= 0) {
            val currentRecord = records[existing]
            val totalSeconds = currentRecord.currentTime + additionalSeconds
            records[existing] = currentRecord.copy(
                currentTime = totalSeconds.coerceAtMost(36000f) // 最多10小时
            )
            saveRecords(records)
        }
    }

    companion object {
        private const val PREFS_NAME = "learning_records"
        private const val KEY_RECORDS = "records"
    }
}

/**
 * 学习统计数据（本地计算）
 */
data class LearningStatisticsData(
    val totalVideos: Int,
    val completedVideos: Int,
    val totalWatchTimeMinutes: Int,
    val masteredConcepts: Int,
    val learningStreak: Int,
    val completionRate: Int
)
