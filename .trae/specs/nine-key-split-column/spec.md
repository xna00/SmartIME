# 九键分词选择区 Spec

## Why
当前九键布局的分词选择区显示在键盘上方，占用候选词栏空间。将分词选择区放在九键布局的最左侧一列，可以更直观地显示分词选项，同时不占用候选词栏空间。

## What Changes
- 修改九键键盘布局，在最左侧添加一列作为分词选择区
- 分词选择区显示当前输入数字序列的所有可能分词
- 用户可以点击分词选项来确认分词

## Impact
- Affected code: 
  - `compose/SimpleHexKeyboard.kt` - 修改 NineKeyKeyboard 布局
  - `compose/SplitSelector.kt` - 可能需要调整为垂直布局

## ADDED Requirements

### Requirement: 九键布局左侧分词选择区
九键布局应在最左侧添加一列作为分词选择区。

#### Scenario: 显示分词选项
- **GIVEN** 用户在九键模式下输入数字序列
- **WHEN** 存在多个可能的分词
- **THEN** 系统在左侧分词选择区显示所有分词选项

#### Scenario: 选择分词
- **GIVEN** 左侧分词选择区显示多个分词选项
- **WHEN** 用户点击某个分词选项
- **THEN** 系统确认该分词，并更新候选词

#### Scenario: 无分词时隐藏
- **GIVEN** 用户未输入任何数字
- **WHEN** 分词选择区没有内容
- **THEN** 分词选择区显示空白或隐藏

## MODIFIED Requirements
无

## REMOVED Requirements
无
