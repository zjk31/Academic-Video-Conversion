package com.jk.academicvideo.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jk.academicvideo.data.model.Note

/**
 * 笔记本地存储（SharedPreferences + Gson）
 */
class NoteStorage(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    /**
     * 获取某个视频的所有笔记
     */
    fun getNotesForVideo(videoId: Int): List<Note> {
        val json = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<Map<Int, List<Note>>>() {}.type
            val allNotes: Map<Int, List<Note>> = gson.fromJson(json, type)
            allNotes[videoId] ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 获取所有笔记（跨所有视频）
     */
    fun getAllNotes(): List<Note> {
        val json = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<Map<Int, List<Note>>>() {}.type
            val allNotes: Map<Int, List<Note>> = gson.fromJson(json, type)
            allNotes.values.flatten()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * 添加笔记
     */
    fun addNote(note: Note) {
        val json = prefs.getString(KEY_NOTES, null) ?: "{}"
        val type = object : TypeToken<MutableMap<Int, MutableList<Note>>>() {}.type
        val allNotes: MutableMap<Int, MutableList<Note>> = try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            mutableMapOf()
        }

        val videoNotes = allNotes.getOrPut(note.videoId) { mutableListOf() }
        videoNotes.add(0, note)  // 新笔记插到最前面

        prefs.edit().putString(KEY_NOTES, gson.toJson(allNotes)).apply()
    }

    /**
     * 删除笔记
     */
    fun deleteNote(videoId: Int, noteId: String) {
        val json = prefs.getString(KEY_NOTES, null) ?: return
        val type = object : TypeToken<MutableMap<Int, MutableList<Note>>>() {}.type
        val allNotes: MutableMap<Int, MutableList<Note>> = try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            return
        }

        allNotes[videoId]?.removeAll { it.id == noteId }
        prefs.edit().putString(KEY_NOTES, gson.toJson(allNotes)).apply()
    }

    companion object {
        private const val PREFS_NAME = "video_notes"
        private const val KEY_NOTES = "notes"
    }
}
