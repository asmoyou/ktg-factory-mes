# 计件工资开发 TODO

## 阶段1：后端 ✅
- [x] 建表：piece_rate_rule / piecework_record / piecework_settlement / piecework_settlement_line（SQL脚本已生成：`mes-service/sql/piecework_tables.sql`）
- [x] 新增领域/Mapper/XML/Service/Controller（包 `com.ktg.mes.pay`），完成：
  - [x] 计价规则 CRUD
  - [x] 计件明细查询/导出
  - [x] 结算单生成/确认/作废/导出
- [x] 报工钩子：`ProFeedbackController.execute` 完成库存后调用 `PieceworkService.createRecords`
- [x] 作废/质检钩子：报工作废、质检结果回写时调整/作废计件记录
- [ ] 权限点与菜单：`mes:pay:piece:rule` / `record` / `settlement`（需在系统菜单管理中配置）
- [x] 基本测试：规则匹配、计价计算、质检扣减、结算锁定（已创建单元测试类，需在IDE或Maven中运行）

## 阶段2：前端（mes-web） ✅ 
- [x] API 封装：pieceRule / pieceRecord / pieceSettlement
- [x] 页面：
  - [x] 计价规则维护（列表+新增/编辑+停用）
  - [x] 计件明细（筛选+导出，只读）
  - [x] 结算单（生成向导、详情/行明细、导出、确认/作废）
- [ ] 报工界面展示匹配单价与预计金额（只读）（可选，非核心功能）
- [ ] 权限与菜单配置同步（需在系统菜单管理中配置）

## 阶段3：验收与文档
- [ ] 执行建表SQL脚本初始化数据库（`mes-service/sql/piecework_tables.sql`）
- [ ] 执行菜单权限SQL脚本（`mes-service/sql/piecework_menu_permission.sql`）或通过系统界面配置
- [x] 配置前端路由（`router/index.js`）✅
- [x] 创建菜单权限配置说明文档（`docs/menu-permission-config.md`）✅
- [x] 创建测试指南文档（`docs/testing-guide.md`）✅
- [x] 创建部署检查清单（`docs/deployment-checklist.md`）✅
- [x] 修复结算单生成逻辑（确认时才更新计件记录状态）✅
- [x] 完善实体类字段（PieceworkSettlementLine）✅
- [ ] 补充接口 Swagger 描述（后端）（可选）
- [x] 更新 `docs/piecework-wage.md` 设计文档 ✅
- [x] 创建 `docs/implementation-summary.md` 实施总结 ✅
- [ ] 前后端联调与冒烟：报工->计件->质检调整->结算->导出（需实际运行环境）

