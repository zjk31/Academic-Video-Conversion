package com.jk.academicvideo.data.model

import com.google.gson.annotations.SerializedName

/**
 * 知识图谱节点
 */
data class KnowledgeNode(
    @SerializedName("id")
    val id: String,  // 节点唯一标识
    @SerializedName("label")
    val label: String,  // 节点显示名称
    @SerializedName("type")
    val type: NodeType,  // 节点类型
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("properties")
    val properties: Map<String, Any>? = null
)

/**
 * 知识图谱关系
 */
data class KnowledgeRelation(
    @SerializedName("source")
    val source: String,  // 源节点ID
    @SerializedName("target")
    val target: String,  // 目标节点ID
    @SerializedName("relation")
    val relation: String,  // 关系类型
    @SerializedName("description")
    val description: String? = null
)

/**
 * 知识图谱数据（节点+关系）
 */
data class KnowledgeGraph(
    @SerializedName("nodes")
    val nodes: List<KnowledgeNode>,
    @SerializedName("relations")
    val relations: List<KnowledgeRelation>
)

/**
 * 视频关联的知识图谱
 */
data class VideoKnowledgeGraph(
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("graph")
    val graph: KnowledgeGraph,
    @SerializedName("main_concepts")
    val mainConcepts: List<String>  // 主要概念列表
)

/**
 * 节点类型枚举
 */
enum class NodeType(val value: String) {
    CONCEPT("concept"),      // 概念
    ENTITY("entity"),        // 实体
    EVENT("event"),          // 事件
    FORMULA("formula"),      // 公式
    DEFINITION("definition"), // 定义
    QUESTION("question")     // 问题
}

/**
 * 学习路径节点
 */
data class LearningPathNode(
    @SerializedName("node")
    val node: KnowledgeNode,
    @SerializedName("video_segments")
    val videoSegments: List<VideoSegmentRef>,  // 关联的视频片段
    @SerializedName("is_mastered")
    val isMastered: Boolean = false
)

/**
 * 视频片段引用
 */
data class VideoSegmentRef(
    @SerializedName("video_id")
    val videoId: Int,
    @SerializedName("start_time")
    val startTime: Float,
    @SerializedName("end_time")
    val endTime: Float
)
