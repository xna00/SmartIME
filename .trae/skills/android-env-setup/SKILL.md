---
name: "android-env-setup"
description: "设置 Android 开发环境变量，包括 JAVA_HOME 和 Android SDK 路径。Invoke when user needs to build Android projects or when encountering Java/SDK path issues."
---

# Android 开发环境设置

此 skill 用于配置 Android 项目构建所需的环境变量。

## 使用场景

- 构建 Android 项目时遇到 Java 版本不兼容问题
- Gradle 构建失败，提示找不到 SDK 或 Java
- 需要设置正确的 JAVA_HOME 和 ANDROID_HOME

## 环境变量设置

### 1. 设置 JAVA_HOME（使用 Android Studio 自带的 Java）

```bash
export JAVA_HOME=$HOME/android-studio-panda2-linux/android-studio/jbr
export PATH=$JAVA_HOME/bin:$PATH
export PATH=$PATH:$HOME/Android/Sdk/platform-tools
```

### 2. 验证 Java 版本

```bash
java -version
```

预期输出：
```
openjdk version "21.0.9" 2025-10-21
```

### 3. 设置 Android SDK 路径（已在 local.properties 中配置）

确保 `local.properties` 文件包含：
```properties
sdk.dir=$HOME/Android/Sdk
```

## 完整构建命令

```bash
export JAVA_HOME=$HOME/android-studio-panda2-linux/android-studio/jbr
export PATH=$JAVA_HOME/bin:$PATH
./gradlew build
```

## 常见问题

### 问题：Gradle 构建失败，提示 Java 版本不兼容

**解决方案**：使用 Android Studio 自带的 Java 21，而不是系统 Java 25。

### 问题：SDK 目录不可写

**解决方案**：
- 确保 SDK 安装在用户可写目录（如 `~/Android/Sdk`）
- 或者使用 Android Studio 的 SDK 管理器安装所需组件

### 问题：找不到 ANDROID_HOME

**解决方案**：
- 在 `local.properties` 中设置 `sdk.dir`
- 或者在 shell 中设置 `export ANDROID_HOME=~/Android/Sdk`

## 验证构建环境

```bash
# 检查 Java
java -version

# 检查 Gradle
./gradlew --version

# 检查 SDK
ls $ANDROID_HOME/platforms/
ls $ANDROID_HOME/build-tools/

# 检查 platform-tools
adb version
```

## 相关路径

| 组件 | 路径 |
|------|------|
| Android Studio | `~/android-studio-panda2-linux/android-studio/` |
| Android SDK | `~/Android/Sdk/` |
| Java (Android Studio 自带) | `~/android-studio-panda2-linux/android-studio/jbr/` |
