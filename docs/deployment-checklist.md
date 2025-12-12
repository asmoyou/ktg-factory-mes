# 计件工资模块部署检查清单

## 一、部署前检查

### 1.1 代码检查
- [ ] 后端代码编译通过（`mvn clean compile`）
- [ ] 前端代码无语法错误（`npm run lint`）
- [ ] 所有文件已提交到版本控制
- [ ] 代码审查完成

### 1.2 数据库检查
- [ ] 数据库备份已完成
- [ ] 数据库版本兼容（MySQL 5.7+ 或 8.0+）
- [ ] 有足够的数据库空间
- [ ] 数据库用户有CREATE TABLE权限

### 1.3 环境检查
- [ ] 测试环境已准备就绪
- [ ] 生产环境已准备就绪
- [ ] 相关配置文件已更新
- [ ] 服务器资源充足

## 二、数据库部署

### 2.1 执行建表SQL
```bash
# 连接数据库
mysql -u用户名 -p数据库名

# 执行建表脚本
source mes-service/sql/piecework_tables.sql;

# 验证表结构
show tables like 'piece%';
describe piece_rate_rule;
describe piecework_record;
describe piecework_settlement;
describe piecework_settlement_line;
```

**检查项：**
- [ ] 4张表创建成功
- [ ] 表结构正确（字段、索引）
- [ ] 字符集为utf8mb4
- [ ] 存储引擎为InnoDB

### 2.2 执行菜单权限SQL
```bash
# 执行菜单权限脚本
source mes-service/sql/piecework_menu_permission.sql;

# 验证菜单创建
select * from sys_menu where menu_name like '%计件%';
```

**检查项：**
- [ ] 主菜单"计件工资管理"创建成功
- [ ] 3个子菜单创建成功
- [ ] 所有按钮权限创建成功
- [ ] 权限标识正确

### 2.3 数据验证
```sql
-- 检查菜单数量
select count(*) from sys_menu where menu_name like '%计件%';
-- 应该返回：1个主菜单 + 3个子菜单 + 11个按钮权限 = 15条记录

-- 检查表结构
select count(*) from information_schema.columns 
where table_schema = '数据库名' 
and table_name in ('piece_rate_rule', 'piecework_record', 'piecework_settlement', 'piecework_settlement_line');
```

## 三、后端部署

### 3.1 编译打包
```bash
cd mes-service
mvn clean package -DskipTests
```

**检查项：**
- [ ] 编译成功，无错误
- [ ] 生成jar包：`ktg-admin/target/ktg-admin.jar`
- [ ] 包大小合理

### 3.2 配置文件检查
检查 `application.yml` 和 `application-druid.yml`：
- [ ] 数据库连接配置正确
- [ ] 端口配置正确
- [ ] 日志配置正确

### 3.3 部署应用
```bash
# 停止旧服务
systemctl stop ktg-admin
# 或
kill -9 $(ps -ef | grep ktg-admin | grep -v grep | awk '{print $2}')

# 备份旧jar包
cp ktg-admin.jar ktg-admin.jar.bak.$(date +%Y%m%d)

# 部署新jar包
cp target/ktg-admin.jar /path/to/deploy/

# 启动服务
systemctl start ktg-admin
# 或
nohup java -jar ktg-admin.jar > /dev/null 2>&1 &
```

**检查项：**
- [ ] 服务启动成功
- [ ] 日志无错误信息
- [ ] 端口监听正常
- [ ] 健康检查通过

### 3.4 接口验证
```bash
# 测试接口是否可访问
curl http://localhost:8080/mes/pay/rule/list

# 应该返回JSON数据或权限错误（说明接口存在）
```

## 四、前端部署

### 4.1 构建前端
```bash
cd mes-web
npm install
npm run build:prod
```

**检查项：**
- [ ] 构建成功
- [ ] 生成dist目录
- [ ] 无构建错误和警告

### 4.2 部署到Web服务器
```bash
# Nginx部署示例
cp -r dist/* /usr/share/nginx/html/mes/

# 或Tomcat部署
cp -r dist/* /path/to/tomcat/webapps/mes/
```

**检查项：**
- [ ] 文件部署成功
- [ ] 静态资源可访问
- [ ] 路由配置正确

### 4.3 前端验证
1. 访问系统首页
2. 检查浏览器控制台无错误
3. 检查网络请求正常

## 五、功能验证

### 5.1 菜单显示验证
- [ ] 登录系统后，左侧菜单显示"计件工资管理"
- [ ] 点击菜单，显示3个子菜单：
  - 计价规则
  - 计件明细
  - 结算单
- [ ] 菜单图标正常显示

### 5.2 权限验证
- [ ] 有权限的用户可以看到菜单和按钮
- [ ] 无权限的用户看不到菜单
- [ ] 无权限操作时提示"没有访问权限"

### 5.3 功能验证
按照 `docs/testing-guide.md` 执行基本功能测试：
- [ ] 计价规则新增/修改/删除
- [ ] 报工后自动生成计件记录
- [ ] 计件明细查询和导出
- [ ] 结算单生成/确认/作废
- [ ] 质检调整计件金额

## 六、性能检查

### 6.1 响应时间
- [ ] 页面加载时间 < 3秒
- [ ] 接口响应时间 < 1秒
- [ ] 查询响应时间 < 2秒

### 6.2 资源使用
- [ ] CPU使用率正常
- [ ] 内存使用正常
- [ ] 数据库连接数正常

## 七、日志检查

### 7.1 应用日志
检查应用日志文件：
- [ ] 无ERROR级别日志
- [ ] 无异常堆栈信息
- [ ] 启动日志正常

### 7.2 数据库日志
检查数据库慢查询日志：
- [ ] 无慢查询（> 1秒）
- [ ] 索引使用正常

## 八、回滚准备

### 8.1 回滚方案
如果部署出现问题，需要回滚：
1. 停止新服务
2. 恢复旧jar包
3. 启动旧服务
4. 如需回滚数据库，执行：
   ```sql
   -- 删除菜单（谨慎操作）
   delete from sys_menu where menu_name like '%计件%';
   
   -- 删除表（谨慎操作，会丢失数据）
   drop table if exists piecework_settlement_line;
   drop table if exists piecework_settlement;
   drop table if exists piecework_record;
   drop table if exists piece_rate_rule;
   ```

### 8.2 备份清单
- [ ] 数据库备份文件
- [ ] 旧jar包备份
- [ ] 配置文件备份
- [ ] 前端dist备份

## 九、部署后监控

### 9.1 监控指标
部署后24小时内监控：
- [ ] 系统运行稳定
- [ ] 无异常错误
- [ ] 用户反馈正常
- [ ] 数据准确性

### 9.2 用户培训
- [ ] 用户手册已更新
- [ ] 用户培训已完成
- [ ] 常见问题已整理

## 十、部署确认

### 10.1 部署完成确认
- [ ] 所有检查项已完成
- [ ] 功能测试通过
- [ ] 性能测试通过
- [ ] 用户验收通过

### 10.2 文档更新
- [ ] 部署文档已更新
- [ ] 用户手册已更新
- [ ] 运维文档已更新

---

**部署负责人签字：** _______________  
**部署日期：** _______________  
**部署版本：** _______________

