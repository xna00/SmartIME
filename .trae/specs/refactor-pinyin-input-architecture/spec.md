# 拼音输入法架构重构 Spec

## Why
当前输入法架构将键盘布局和输入引擎耦合在一起，导致每增加一种键盘布局就需要实现一个新的输入引擎。需要设计一个解耦的架构，使键盘布局和输入引擎分离，支持多种键盘布局（26键全拼、双拼、9键等）共用同一套输入引擎。

## What Changes
- 创建统一的按键映射接口，支持不同键盘布局到拼音的映射
- 重构拼音分词引擎，支持单拼音串和多拼音串的分词
- 创建分词选择组件，用于多拼音串情况下选择分词
- 统一候选词生成逻辑

## Impact
- Affected code: 
  - `ime/ChineseInputEngine.kt` - 重构为通用拼音引擎
  - `ime/NineKeyEngine.kt` - 移除，功能合并到通用引擎
  - `compose/SimpleHexKeyboard.kt` - 适配新架构
  - 新增 `ime/KeyMapping.kt` - 按键映射接口
  - 新增 `ime/PinyinSplitter.kt` - 拼音分词器
  - 新增 `compose/SplitSelector.kt` - 分词选择组件

## ADDED Requirements

### Requirement: 按键映射接口
系统应提供统一的按键映射接口，支持不同键盘布局到拼音的映射。

#### Scenario: 26键全拼映射
- **WHEN** 用户在26键布局按下 'n' 键
- **THEN** 系统映射为拼音字母 'n'

#### Scenario: 26键双拼映射
- **WHEN** 用户在双拼布局按下 'k' 键（在声母位置）
- **THEN** 系统映射为声母 'k'
- **WHEN** 用户在双拼布局按下 'k' 键（在韵母位置）
- **THEN** 系统映射为韵母 'ing'

#### Scenario: 9键映射
- **WHEN** 用户在9键布局按下 '6' 键
- **THEN** 系统映射为可能的字母列表 ['m', 'n', 'o']

### Requirement: 拼音分词
系统应根据按键映射结果进行拼音分词。

#### Scenario: 单拼音串分词（26键布局）
- **WHEN** 用户输入 "nihao"
- **THEN** 系统分词为 ["ni", "hao"]

#### Scenario: 多拼音串分词（9键布局）
- **WHEN** 用户输入 "6364"
- **THEN** 系统生成多个可能的拼音串组合，如 ["meng"], ["neng"], ["me", "ni"] 等
- **AND** 系统默认选择第一个分词结果
- **AND** 系统在分词选择区显示所有可能的分词选项

### Requirement: 分词选择
当存在多个可能的拼音串时，系统应提供分词选择功能。

#### Scenario: 选择分词
- **GIVEN** 用户输入 "6364"，系统显示分词选择区
- **WHEN** 用户点击分词区的 "me"
- **THEN** 系统确认第一个拼音为 "me"
- **AND** 系统对剩余部分 "64" 继续分词

### Requirement: 候选词显示
系统应根据分词结果显示对应的候选词。

#### Scenario: 显示候选词
- **GIVEN** 分词结果为 ["ni", "hao"]
- **THEN** 系统显示候选词 "你好"、"你好吗" 等

## MODIFIED Requirements
无

## REMOVED Requirements
无
