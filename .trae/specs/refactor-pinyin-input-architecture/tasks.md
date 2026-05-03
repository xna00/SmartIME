# Tasks

- [x] Task 1: 创建按键映射接口和实现
  - [x] SubTask 1.1: 创建 KeyMapping 接口，定义按键到拼音的映射方法
  - [x] SubTask 1.2: 实现 QwertyKeyMapping（26键全拼映射）
  - [x] SubTask 1.3: 实现 DoublePinyinKeyMapping（双拼映射）
  - [x] SubTask 1.4: 实现 NineKeyMapping（9键映射）

- [x] Task 2: 创建拼音分词器
  - [x] SubTask 2.1: 创建 PinyinSplitter 接口，定义分词方法
  - [x] SubTask 2.2: 实现单拼音串分词器 SinglePinyinSplitter
  - [x] SubTask 2.3: 实现多拼音串分词器 MultiPinyinSplitter
  - [x] SubTask 2.4: 集成声母韵母规则进行有效拼音判断

- [x] Task 3: 重构拼音输入引擎
  - [x] SubTask 3.1: 创建统一的 PinyinInputEngine 类
  - [x] SubTask 3.2: 支持注入不同的 KeyMapping 实现
  - [x] SubTask 3.3: 支持单拼音串和多拼音串模式
  - [x] SubTask 3.4: 实现候选词生成逻辑

- [x] Task 4: 创建分词选择组件
  - [x] SubTask 4.1: 创建 SplitSelector Compose 组件
  - [x] SubTask 4.2: 显示所有可能的分词选项
  - [x] SubTask 4.3: 支持用户选择分词

- [x] Task 5: 重构键盘组件
  - [x] SubTask 5.1: 修改 SimpleHexKeyboard 使用新架构
  - [x] SubTask 5.2: 26键布局使用 QwertyKeyMapping
  - [x] SubTask 5.3: 9键布局使用 NineKeyMapping 并显示分词选择区

- [x] Task 6: 清理旧代码
  - [x] SubTask 6.1: 移除 ChineseInputEngine.kt
  - [x] SubTask 6.2: 移除 NineKeyEngine.kt

- [x] Task 7: 测试验证
  - [x] SubTask 7.1: 测试26键全拼输入
  - [x] SubTask 7.2: 测试9键输入和分词选择
  - [x] SubTask 7.3: 测试候选词显示和选择

# Task Dependencies
- [Task 3] depends on [Task 1, Task 2]
- [Task 4] depends on [Task 2]
- [Task 5] depends on [Task 3, Task 4]
- [Task 6] depends on [Task 5]
- [Task 7] depends on [Task 5, Task 6]
