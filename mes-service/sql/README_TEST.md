# 计件工资模块测试说明

## 文件说明

1. **piecework_test_data.sql** - 测试数据SQL脚本
   - 包含6条计价规则测试数据
   - 涵盖不同的计价方式、优先级、有效期等场景

2. **test_piecework_api.http** - REST Client接口测试脚本
   - 适用于 IntelliJ IDEA 或 VS Code 的 REST Client 插件
   - 包含完整的CRUD操作和错误测试用例

3. **test_piecework_api.py** - Python自动化测试脚本
   - 需要安装 requests 库：`pip install requests`
   - 自动执行所有测试用例

## 使用步骤

### 方法1：使用SQL脚本导入测试数据

```bash
# 连接数据库后执行
mysql -u root -p your_database < piecework_test_data.sql

# 或使用数据库客户端工具执行SQL文件
```

### 方法2：使用REST Client测试接口

1. 在 IntelliJ IDEA 或 VS Code 中安装 REST Client 插件
2. 打开 `test_piecework_api.http` 文件
3. 修改配置：
   - `@baseUrl` - 修改为实际的服务地址
4. **登录步骤**：
   - 先执行 `GET {{baseUrl}}/captchaImage` 获取验证码
   - 从响应中获取 `uuid` 和识别验证码图片（base64编码）
   - 执行登录请求，填入验证码和uuid
   - 从登录响应中获取 `token`，更新 `@token` 变量
5. 点击每个请求上方的 "Run" 按钮执行测试

**注意**：如果系统配置中验证码开关已关闭（`sys.account.captchaOnOff = false`），登录时 `code` 和 `uuid` 可以为空字符串。

### 方法3：使用Python脚本自动化测试

```bash
# 安装依赖
pip install requests pillow

# 修改脚本中的配置
# BASE_URL = "http://localhost:8080"
# USERNAME = "admin"
# PASSWORD = "admin123"

# 运行测试
python test_piecework_api.py
```

**Python脚本说明**：
- 脚本会自动获取验证码
- 如果安装了Pillow，会自动显示验证码图片
- 需要手动输入验证码内容
- 如果验证码错误，会自动重试
- 如果系统验证码开关已关闭，会自动跳过验证码

## 测试数据说明

### 计价规则测试数据

| 规则ID | 产品编码 | 工序编码 | 计价方式 | 单价 | 优先级 | 状态 | 说明 |
|--------|---------|---------|---------|------|--------|------|------|
| 1 | ITEM001 | PROC001 | QUALIFIED | 10.00 | 10 | 启用 | 按合格数计价 |
| 2 | ITEM001 | PROC002 | TOTAL | 8.00 | 10 | 启用 | 按总报工数计价 |
| 3 | ITEM002 | PROC001 | QUALIFIED_MINUS_NG | 12.00 | 10 | 启用 | 按合格扣不良计价，不良扣80% |
| 4 | ITEM003 | PROC003 | QUALIFIED | 15.00 | 10 | 启用 | 有效期至2025年底 |
| 5 | ITEM001 | PROC001 | QUALIFIED | 12.00 | 20 | 启用 | 高优先级规则 |
| 6 | ITEM004 | PROC001 | QUALIFIED | 20.00 | 10 | 停用 | 已停用的规则 |

### 测试场景

1. **优先级匹配测试**
   - 产品ITEM001 + 工序PROC001 应该匹配规则5（优先级20，单价12元）
   - 而不是规则1（优先级10，单价10元）

2. **不同计价方式测试**
   - 规则1：按合格数计价
   - 规则2：按总报工数计价
   - 规则3：按合格扣不良计价

3. **有效期测试**
   - 规则4有生效期限，在有效期外不应匹配

4. **状态过滤测试**
   - 规则6已停用，不应被匹配

## 已修复的问题

### 1. 参数验证增强
- 添加了必填字段验证（产品编码、工序编码、单价）
- 添加了单价必须大于0的验证
- 添加了默认值设置（状态、不良扣减比例、优先级）

### 2. 错误处理改进
- 使用 `ServiceException` 抛出明确的错误信息
- 便于前端显示和调试

### 3. 默认值设置
- 状态默认为"0"（启用）
- 不良扣减比例默认为1.0000（全扣）
- 优先级默认为0
- 计价方式默认为"QUALIFIED"（按合格数计价）

## 常见问题

### Q1: 登录时验证码识别困难怎么办？
**A:** 可以在系统配置中临时关闭验证码：
```sql
-- 关闭验证码（仅用于测试环境）
UPDATE sys_config SET config_value = 'false' WHERE config_key = 'sys.account.captchaOnOff';
```
测试完成后建议重新开启：
```sql
-- 开启验证码
UPDATE sys_config SET config_value = 'true' WHERE config_key = 'sys.account.captchaOnOff';
```

### Q2: 新增规则时报错"产品物料编码不能为空"
**A:** 确保请求体中包含 `itemCode` 字段，且不为空字符串。

### Q3: 新增规则时报错"单价必须大于0"
**A:** 确保 `price` 字段的值大于0，不能为0或负数。

### Q4: 如何测试优先级匹配？
**A:** 创建多条相同产品+工序的规则，设置不同的优先级，系统会自动选择优先级最高的规则。

### Q5: 如何测试有效期？
**A:** 创建规则时设置 `effectiveFrom` 和 `effectiveTo`，系统只会在有效期内匹配规则。

### Q6: Python脚本提示"未安装PIL/Pillow"
**A:** 安装Pillow库：`pip install pillow`。如果不安装，脚本仍然可以运行，但不会显示验证码图片，需要手动查看验证码。

## 下一步

1. 执行测试数据SQL脚本，导入测试数据
2. 使用接口测试脚本验证功能
3. 根据实际业务需求调整测试数据
4. 进行集成测试，验证报工->计件->结算的完整流程

