# AcademicVideo - 学术视频智能学习App

基于语音摘要的学术视频Android学习工具，支持视频转写、智能摘要、知识图谱和学习记录功能。

## 项目概述

AcademicVideo 是一款面向学术研究的视频学习应用，帮助用户高效学习和整理B站等平台的学术视频内容。

## 技术架构

### Android端
- **语言**: Kotlin
- **UI框架**: Jetpack Compose + Material Design 3
- **架构模式**: MVVM + Clean Architecture
- **网络**: Retrofit + OkHttp
- **视频播放**: ExoPlayer
- **导航**: Navigation Component
- **依赖注入**: Hilt

### 后端服务
- **框架**: FastAPI + Uvicorn
- **异步任务**: Celery + Redis
- **数据库**: PostgreSQL + Neo4j
- **语音识别**: 腾讯云ASR
- **智能摘要**: DeepSeek API
- **视频下载**: BBDown + FFmpeg

## 功能特性

### 视频处理
- B站视频链接解析与下载
- 音频提取与转WAV格式
- 语音转文字（ASR）
- 智能摘要生成
- 关键词提取

### 学习工具
- 视频文稿查看
- 知识点收藏
- 学习进度追踪
- 笔记记录
- 知识图谱可视化

### 用户功能
- 用户登录/注册
- 个人学习记录
- 学习数据统计

## 项目结构

```
test2/
├── app/
│   └── src/main/
│       ├── java/com/jk/academicvideo/
│       │   ├── data/           # 数据层
│       │   │   ├── model/      # 数据模型
│       │   │   ├── remote/     # API接口
│       │   │   └── repository/ # 仓库类
│       │   ├── ui/             # UI层
│       │   │   ├── auth/       # 认证页面
│       │   │   ├── video/      # 视频页面
│       │   │   └── learning/   # 学习页面
│       │   └── util/           # 工具类
│       └── res/                # 资源文件
├── gradle/                     # Gradle配置
└── build.gradle.kts            # 构建脚本
```

## 开发环境

- **Android Studio**: 最新版本
- **Gradle**: 9.x
- **Kotlin**: 2.0+
- **compileSdk**: 36
- **minSdk**: 24

## 快速开始

1. 克隆项目
2. 配置后端服务器地址
3. 使用Android Studio打开
4. 同步Gradle并运行

## 许可证

MIT License

## 作者

祝健康
西南大学 商贸学院
信息管理与信息系统专业