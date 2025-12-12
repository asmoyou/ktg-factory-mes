# 测试中发现的问题及修复说明

## 问题1：日期格式错误 ✅ 已修复

### 错误信息
```
Cannot deserialize value of type `java.util.Date` from String "2025-01-01 00:00:00"
```

### 原因
后端期望 ISO 8601 格式的日期时间字符串：`yyyy-MM-dd'T'HH:mm:ss`

### 修复
已更新测试脚本，将日期格式从 `"2025-01-01 00:00:00"` 改为 `"2025-01-01T00:00:00"`

### 文件
- `test_piecework_api.py` ✅
- `test_piecework_api.http` ✅

## 问题2：SQL字段名错误 ⚠️ 需要重新编译

### 错误信息
```
Unknown column 'id' in 'field list'
Unknown column 'price' in 'field list'
```

### 原因
编译后的jar包可能是旧版本，使用了错误的字段名：
- 查询时使用了 `id`，但数据库表是 `rule_id`
- 插入时使用了 `price`，但数据库表是 `unit_price`

### 检查代码
代码中的 Mapper XML 是正确的：
- `baseColumns` 使用 `rule_id` 和 `unit_price` ✅
- `insert` 语句使用 `unit_price` 列名 ✅

### 解决方案

**需要重新编译代码：**

```bash
cd mes-service
mvn clean install -DskipTests
```

或者只编译 ktg-mes 模块：

```bash
cd mes-service/ktg-mes
mvn clean install -DskipTests
```

### 验证
重新编译后，检查生成的jar包中的 Mapper XML 是否正确：
- 确认 `baseColumns` 使用 `rule_id` 而不是 `id`
- 确认 `insert` 语句使用 `unit_price` 而不是 `price`

## 问题3：验证码已支持 ✅ 已修复

测试脚本已支持验证码：
- 自动获取验证码
- 显示验证码图片（需要安装 Pillow）
- 手动输入验证码
- 验证码错误自动重试

## 测试步骤

1. **重新编译代码**
   ```bash
   cd mes-service
   mvn clean install -DskipTests
   ```

2. **重启应用**
   - 停止当前运行的应用
   - 启动新编译的应用

3. **运行测试**
   ```bash
   cd mes-service/sql
   python test_piecework_api.py
   ```

## 注意事项

1. **日期格式**：所有日期时间字段必须使用 ISO 8601 格式：`yyyy-MM-dd'T'HH:mm:ss`
2. **字段名**：确保使用正确的数据库字段名（`rule_id`, `unit_price`）
3. **验证码**：如果验证码识别困难，可以临时关闭验证码（仅测试环境）

