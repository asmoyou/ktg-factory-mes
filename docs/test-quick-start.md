# 测试快速运行指南

## ✅ 已修复的问题

1. **缺少测试依赖** - 已添加 `spring-boot-starter-test`、`junit`、`junit-vintage-engine`
2. **找不到 Spring Boot 配置** - 已创建 `PieceworkTestApplication` 测试配置类
3. **缺少 MyBatis Mapper 扫描** - 已添加 `@MapperScan` 注解
4. **缺少数据库配置** - 已配置 H2 内存数据库用于测试

## 运行测试

### 方式1：在ktg-mes模块中运行（推荐）

```powershell
# 进入ktg-mes模块目录
cd mes-service\ktg-mes

# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=PieceworkServiceTest
mvn test -Dtest=PieceRateRuleControllerTest

# 运行特定测试方法
mvn test -Dtest=PieceworkServiceTest#testRuleCRUD
```

### 方式2：在IDE中运行（最简单）

**IntelliJ IDEA：**
1. 打开测试文件
2. 右键点击类名或方法名
3. 选择 "Run 'PieceworkServiceTest'" 或 "Run 'testRuleCRUD()'"

**Eclipse：**
1. 打开测试文件
2. 右键点击 → Run As → JUnit Test

## 注意事项

- 测试使用 H2 内存数据库，不需要真实数据库连接
- 测试会自动创建和销毁表结构
- 如果测试失败，请检查：
  1. 是否已执行建表SQL（`mes-service/sql/piecework_tables.sql`）
  2. 测试配置文件是否正确（`src/test/resources/application-test.yml`）

## 问题排查

如果遇到 `No tests matching pattern "PieceworkServiceTest" were executed!` 错误，请按以下方式运行：

## 解决方案

### 方式1：在ktg-mes模块中运行（推荐）

```powershell
# 进入ktg-mes模块目录
cd mes-service\ktg-mes

# 运行Service测试
mvn test -Dtest=PieceworkServiceTest

# 运行Controller测试
mvn test -Dtest=PieceRateRuleControllerTest

# 运行所有测试
mvn test
```

### 方式2：从根目录指定模块运行

```powershell
# 在mes-service根目录
cd mes-service

# 指定模块运行测试
mvn test -pl ktg-mes -Dtest=PieceworkServiceTest
```

### 方式3：在IDE中运行（最简单）

**IntelliJ IDEA：**
1. 打开测试文件：`ktg-mes/src/test/java/com/ktg/mes/pay/service/PieceworkServiceTest.java`
2. 右键点击类名或方法名
3. 选择 "Run 'PieceworkServiceTest'" 或 "Run 'testRuleCRUD()'"

**Eclipse：**
1. 打开测试文件
2. 右键点击 → Run As → JUnit Test

## 为什么会出现这个错误？

Maven在根目录运行时，会在所有模块中查找测试类。由于测试类在 `ktg-mes` 模块中，而Maven首先检查 `ktg-common` 模块，所以会报错。

## 验证测试类位置

确保测试类在以下位置：
- ✅ `mes-service/ktg-mes/src/test/java/com/ktg/mes/pay/service/PieceworkServiceTest.java`
- ✅ `mes-service/ktg-mes/src/test/java/com/ktg/mes/pay/controller/PieceRateRuleControllerTest.java`

## 如果还是不行

1. **清理并重新编译：**
   ```powershell
   cd mes-service
   mvn clean install -DskipTests
   cd ktg-mes
   mvn test
   ```

2. **检查Maven配置：**
   确保 `ktg-mes/pom.xml` 中有测试依赖：
   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-test</artifactId>
       <scope>test</scope>
   </dependency>
   ```

3. **检查Java版本：**
   确保使用Java 8或更高版本

## 测试前准备

1. **执行建表SQL：**
   ```sql
   source mes-service/sql/piecework_tables.sql;
   ```

2. **配置数据库连接：**
   确保 `application.yml` 中的数据库配置正确

3. **确保服务可启动：**
   测试需要完整的Spring Boot上下文，确保应用能正常启动

---

**推荐使用IDE运行测试，最简单快捷！**

