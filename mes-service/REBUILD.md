# 重新编译和部署说明

## 问题
应用使用的是Maven本地仓库中的旧jar包（`ktg-mes-3.8.2.jar`），其中包含错误的SQL字段名。

## 解决方案

### 方法1：清理并重新编译（推荐）

```bash
# 1. 进入项目根目录
cd mes-service

# 2. 清理Maven缓存和编译产物
mvn clean

# 3. 删除本地仓库中的旧jar包（可选，如果方法1不行）
# Windows:
del /s /q "%USERPROFILE%\.m2\repository\com\ktg\ktg-mes\3.8.2\*.jar"
# 或手动删除：C:\Users\36527\.m2\repository\com\ktg\ktg-mes\3.8.2\

# 4. 重新编译并安装到本地仓库
mvn clean install -DskipTests

# 5. 重启应用
```

### 方法2：只编译ktg-mes模块

```bash
cd mes-service/ktg-mes
mvn clean install -DskipTests
```

### 方法3：强制更新依赖

```bash
cd mes-service
mvn clean install -U -DskipTests
```

## 验证

重新编译后，检查生成的jar包：

1. 找到jar包位置：
   ```
   mes-service/ktg-mes/target/ktg-mes-3.8.2.jar
   ```

2. 解压jar包（或使用压缩软件打开），检查：
   ```
   mapper/pay/PieceRateRuleMapper.xml
   ```

3. 确认XML文件中：
   - `baseColumns` 使用 `rule_id` 而不是 `id`
   - `insert` 语句使用 `unit_price` 而不是 `price`

## 如果问题仍然存在

1. **检查应用启动配置**：
   - 确认应用使用的是新编译的jar包
   - 检查classpath配置

2. **清理IDE缓存**：
   - IntelliJ IDEA: File -> Invalidate Caches / Restart
   - Eclipse: Project -> Clean

3. **检查是否有多个版本**：
   ```bash
   # 查找所有ktg-mes jar包
   dir /s /b "%USERPROFILE%\.m2\repository\com\ktg\ktg-mes\*.jar"
   ```

4. **手动替换jar包**（最后手段）：
   - 停止应用
   - 复制新编译的jar包到应用lib目录
   - 删除旧jar包
   - 重启应用

