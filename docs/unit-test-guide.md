# 计件工资模块单元测试指南

## 一、测试类说明

### 1.1 Service层测试
- **文件**：`mes-service/ktg-mes/src/test/java/com/ktg/mes/pay/service/PieceworkServiceTest.java`
- **测试内容**：
  - 计价规则CRUD操作
  - 规则匹配逻辑
  - 三种计价方式
  - 计件明细查询
  - 结算单生成/确认/作废
  - 已确认结算单保护

### 1.2 Controller层测试
- **文件**：`mes-service/ktg-mes/src/test/java/com/ktg/mes/pay/controller/PieceRateRuleControllerTest.java`
- **测试内容**：
  - 新增计价规则接口
  - 查询规则列表接口
  - 查询单个规则接口
  - 更新规则接口
  - 删除规则接口

## 二、运行测试

### 2.1 推荐方式：在ktg-mes模块中运行
```bash
# 进入ktg-mes模块目录
cd mes-service/ktg-mes

# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=PieceworkServiceTest
mvn test -Dtest=PieceRateRuleControllerTest

# 运行特定测试方法
mvn test -Dtest=PieceworkServiceTest#testRuleCRUD
```

### 2.2 从根目录指定模块运行
```bash
cd mes-service

# 运行ktg-mes模块的所有测试
mvn test -pl ktg-mes

# 运行特定测试类
mvn test -pl ktg-mes -Dtest=PieceworkServiceTest
mvn test -pl ktg-mes -Dtest=PieceRateRuleControllerTest
```

### 2.3 如果遇到"找不到测试"错误
```bash
# 方式1：跳过未找到的测试
cd mes-service/ktg-mes
mvn test -Dtest=PieceworkServiceTest -Dsurefire.failIfNoSpecifiedTests=false

# 方式2：确保测试类在正确的位置
# 测试类应该在：ktg-mes/src/test/java/com/ktg/mes/pay/
```

### 2.4 在IDE中运行（推荐）
1. **IntelliJ IDEA**：
   - 右键点击测试类 → Run 'PieceworkServiceTest'
   - 或右键点击测试方法 → Run 'testRuleCRUD()'

2. **Eclipse**：
   - 右键点击测试类 → Run As → JUnit Test

### 2.5 常见问题解决

**问题1：找不到测试类**
- 确保测试类在 `ktg-mes/src/test/java/` 目录下
- 确保测试类名以 `Test` 结尾
- 确保测试方法有 `@Test` 注解

**问题2：Spring上下文加载失败**
- 确保数据库连接配置正确
- 确保所有依赖模块已编译
- 尝试先编译整个项目：`mvn clean install -DskipTests`

**问题3：模块依赖问题**
- 如果测试需要访问其他模块，确保在 `ktg-mes/pom.xml` 中已添加依赖
- 或使用 `mvn test -pl ktg-mes -am` 同时编译依赖模块

## 三、测试前准备

### 3.1 数据库准备
1. 执行建表SQL：`mes-service/sql/piecework_tables.sql`
2. 确保数据库连接配置正确
3. 测试使用 `@Transactional` 注解，测试结束后会自动回滚

### 3.2 依赖检查
确保以下依赖已配置：
- JUnit 4.x
- Spring Boot Test
- Spring Security Test（用于Controller测试）

## 四、测试覆盖范围

### 4.1 Service层测试覆盖
- ✅ 计价规则CRUD
- ✅ 规则匹配（优先级、有效期）
- ✅ 三种计价方式（QUALIFIED、TOTAL、QUALIFIED_MINUS_NG）
- ✅ 计件明细查询
- ✅ 结算单生成
- ✅ 结算单确认
- ✅ 结算单作废
- ✅ 已确认结算单保护

### 4.2 Controller层测试覆盖
- ✅ 新增规则接口
- ✅ 查询规则列表接口
- ✅ 查询单个规则接口
- ✅ 更新规则接口
- ✅ 删除规则接口
- ✅ 权限验证

## 五、已知问题

### 5.1 集成测试限制
部分测试需要完整的业务数据（如报工、工单等），如果相关表不存在或数据不完整，测试会跳过相关用例。这是正常的，因为：
- 单元测试主要测试业务逻辑
- 集成测试需要完整的测试环境

### 5.2 数据库依赖
测试需要连接真实的数据库，确保：
- 数据库服务已启动
- 数据库连接配置正确
- 有足够的权限执行DDL和DML操作

## 六、测试结果解读

### 6.1 成功标志
- 所有测试方法通过（绿色）
- 无异常堆栈信息
- 断言全部通过

### 6.2 失败处理
如果测试失败：
1. 查看错误信息，定位问题
2. 检查数据库连接和配置
3. 检查测试数据是否完整
4. 查看日志文件获取详细信息

## 七、扩展测试

### 7.1 添加新测试用例
在现有测试类中添加新的 `@Test` 方法：
```java
@Test
public void testNewFeature() {
    // 测试代码
}
```

### 7.2 测试数据准备
使用 `@Before` 方法准备测试数据：
```java
@Before
public void setUp() {
    // 准备测试数据
}
```

## 八、持续集成

### 8.1 CI/CD配置
在CI/CD流水线中添加测试步骤：
```yaml
- name: Run Tests
  run: mvn test
```

### 8.2 测试报告
Maven测试会生成测试报告：
- 位置：`target/surefire-reports/`
- 格式：XML和TXT

---

**注意**：测试使用事务回滚，不会影响实际数据库数据。

