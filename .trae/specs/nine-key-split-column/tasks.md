# Tasks

- [x] Task 1: 创建垂直分词选择组件
  - [x] SubTask 1.1: 创建 VerticalSplitSelector Compose 组件
  - [x] SubTask 1.2: 支持垂直滚动显示分词选项
  - [x] SubTask 1.3: 支持点击选择分词

- [x] Task 2: 修改九键键盘布局
  - [x] SubTask 2.1: 在 NineKeyKeyboard 中添加左侧分词列
  - [x] SubTask 2.2: 调整数字键布局，从 4 列改为 5 列（左侧分词列 + 4 列数字键）
  - [x] SubTask 2.3: 集成 VerticalSplitSelector 到左侧列

- [x] Task 3: 移除顶部分词选择区
  - [x] SubTask 3.1: 从 SimpleHexKeyboard 中移除九键模式下的 SplitSelector

- [x] Task 4: 测试验证
  - [x] SubTask 4.1: 测试分词选择区显示
  - [x] SubTask 4.2: 测试分词选择功能

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 2]
- [Task 4] depends on [Task 3]
