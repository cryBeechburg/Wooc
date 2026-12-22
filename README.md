# WOOC

> 中国大学慕课（MOOC）习题核验 Android 客户端 · 学习交流项目

## 项目简介

说实话这个网课真的学不到一点东西，老师讲课也是机械式地读PPT，能看出来没一个自愿的QAQ

- **项目定位**：WOOC 是一款面向大学生的网课学习辅助 Android 应用，致力于将无用的时间放在热爱的地方。
- **主要功能**：仅支持单元测验【选择、多选、填空以及部分简答】，开放题和spoc课程提交前自测，防止提交答案为空
- **技术实现**：基于 Kotlin 与 Material Design 构建，采用 Retrofit + OkHttp 完成网络通信，并结合【SM4 / MD5 / RSA】保障登录与数据传输安全。使用国产SM4加密算法，key和iv随机生成，然后用RSA公钥包裹，老套路了，服务端和客户端各一套公私钥都dump出来了详见源代码
- **项目说明**：本项目仅供学习交流使用，如不当使用造成的后果一切由使用者本人承担。

## 技术栈

| 类别 | 说明 |
| --- | --- |
| 开发语言 | Kotlin |
| 界面 | XML View + ViewBinding、Material Components、ConstraintLayout、ViewPager2、Navigation |
| 网络 | Retrofit 3、OkHttp 5、Gson、Kotlin Coroutines |
| 图片加载 | Glide |
| 安全与加密 | BouncyCastle（SM4 / RSA） |
| 构建工具 | Gradle 9.3.1（Kotlin DSL）、Android Gradle Plugin 9.1.0 |
| 系统版本 | minSdk 24（Android 7.0）、targetSdk / compileSdk 36 |
| 应用版本 | v1.1.0（versionCode 2） |

## 项目结构

```text
.
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/wooc/
│       │   │   ├── adapter/      # 课程、测验、考试、答案列表适配器
│       │   │   ├── dialog/       # 通用双按钮弹窗
│       │   │   ├── fragment/     # 课程列表 / 个人中心
│       │   │   ├── model/        # 数据模型与答案计算
│       │   │   ├── network/      # Retrofit 接口与客户端
│       │   │   └── util/         # 加密、登录参数、Token 管理
│       │   └── res/              # 布局、图标、主题等资源
│       ├── test/                 # 单元测试
│       └── androidTest/          # 仪器测试
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/                  # Gradle Wrapper
├── release/
│   └── app-release.apk           # 已签名 Release 安装包（v1.1.0）
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
└── README.md
```

## 快速开始

### 环境要求

- Android Studio（支持 AGP 9.1.0）
- JDK 21
- Android SDK 36

### 构建项目

1. 克隆仓库：

   ```bash
   git clone <你的仓库地址>
   cd <仓库目录>
   ```

2. 使用 Android Studio 打开项目，等待 Gradle 同步完成；或在根目录创建 `local.properties` 并填写本机 SDK 路径：

   ```properties
   sdk.dir=你的 Android SDK 路径
   ```

3. 构建 Debug 包：

   ```bash
   ./gradlew assembleDebug
   ```

   输出路径：`app/build/outputs/apk/debug/app-debug.apk`



## 下载安装

| 文件 | 版本 | 大小 | 系统要求 |
| --- | --- | --- | --- |
| [release/app-release.apk](release/app-release.apk) | v1.1.0 | 约 10.1 MB | Android 7.0（API 24）及以上 |

## 免责声明

1. 本项目仅供个人学习、研究与技术交流使用，请勿用于任何商业或非法用途。
2. 请勿传播本项目及相关安装包，下载后请于 24 小时内删除。
3. 使用本项目所产生的任何后果由使用者自行承担。
