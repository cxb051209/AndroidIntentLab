// 顶层构建文件：集中声明插件版本，避免各模块版本不一致
// 版本对齐本机已缓存并验证可用的工具链，保证 Gradle 同步一次成功
// 注意：AGP 9.x 已内置 Kotlin 编译支持，无需再声明 org.jetbrains.kotlin.android 插件
plugins {
    id("com.android.application") version "9.2.0" apply false
}
