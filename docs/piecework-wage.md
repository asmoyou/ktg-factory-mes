# 计件工资模块设计说明

## 1. 目标与范围
- 目标：在现有 MES 报工流程上，按“产品 + 工序”计算计件工资，生成明细并支持周期结算，对质检不良执行扣款。
- 范围：单人报工计价，不含多人分摊；质检不良扣减；支持导出/结算单生成；不改动库存、工单、报工原有行为。

## 2. 业务流程概览
1) 报工执行（现有 `ProFeedbackController.execute` / Service）完成产出与库存处理。  
2) 计件规则匹配：按产品+工序查有效规则，确定计价单价、计价方式。  
3) 生成计件明细：记录报工数量、合格/不良、扣款后计价数量与金额，状态初始为`UNSETTLED`。  
4) 质检结果回写：若质检判定不良数量变更，更新明细的计价数量与金额。  
5) 结算：按周期/人员/时间段汇总未结明细生成结算单，审核后锁定；支持导出。  
6) 作废/撤销：报工作废时同步作废计件明细，已结明细需先反结算。

## 3. 数据模型

### 3.1 计价规则表 `piece_rate_rule`
| 字段 | 说明 |
| ---- | ---- |
| id | 主键 |
| item_code / item_id | 产品/物料 |
| process_code / process_id | 工序 |
| pricing_method | 计价方式：`QUALIFIED`(合格数)、`TOTAL`(总报工数)、`QUALIFIED_MINUS_NG`(合格扣不良) |
| price | 单价(Decimal) |
| ng_deduction_ratio | 不良扣减比例，0~1，默认 1 全扣 |
| effective_from / effective_to | 生效时间区间 |
| priority | 匹配优先级（数字越大优先） |
| status | 启用/停用 |
| remark | 备注 |
> 匹配规则：按 item+process 过滤有效期与启用状态，取最高 priority，若并列取最新创建时间。

### 3.2 计件明细表 `piecework_record`
| 字段 | 说明 |
| ---- | ---- |
| id | 主键 |
| feedback_id | 报工记录ID |
| workorder_id / task_id | 关联工单/任务 |
| item_id / item_code | 产品 |
| process_id / process_code | 工序 |
| workstation_id | 工作站 |
| user_name / nick_name | 报工人（单人） |
| qty_feedback | 本次报工数量 |
| qty_ok | 合格数 |
| qty_ng | 不良数 |
| pricing_method | 计价方式冗余 |
| unit_price | 单价 |
| qty_priced | 计价数量（依据计价方式和扣减规则计算） |
| amount | 计件金额 = qty_priced * unit_price |
| status | `UNSETTLED`/`SETTLED`/`VOID` |
| settle_id | 结算单ID（已结后填充） |
| created_at / updated_at | |

计价数量计算：  
- `QUALIFIED`: qty_ok  
- `TOTAL`: qty_feedback  
- `QUALIFIED_MINUS_NG`: max(qty_ok - qty_ng * ng_deduction_ratio, 0)

### 3.3 结算单表 `piecework_settlement` 与行 `piecework_settlement_line`
主表：
- id, settlement_code, period_from, period_to
- target_type: `USER`/`GROUP`（先支持 USER）
- target_id / target_name
- total_qty, total_amount
- status: `DRAFT`/`CONFIRMED`/`VOID`
- created_by, confirmed_by, timestamps

行表：
- id, settlement_id
- record_id (piecework_record.id)
- qty_priced, unit_price, amount
- feedback_id, workorder_id, process_code

### 3.4 建表草案（MySQL）
```sql
CREATE TABLE piece_rate_rule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id BIGINT,
  item_code VARCHAR(64) NOT NULL,
  process_id BIGINT,
  process_code VARCHAR(64) NOT NULL,
  pricing_method VARCHAR(32) NOT NULL,           -- QUALIFIED / TOTAL / QUALIFIED_MINUS_NG
  price DECIMAL(18,6) NOT NULL,
  ng_deduction_ratio DECIMAL(5,4) DEFAULT 1.0000,
  effective_from DATETIME NOT NULL,
  effective_to DATETIME DEFAULT NULL,
  priority INT DEFAULT 1,
  status TINYINT DEFAULT 1,                      -- 1 启用 0 停用
  remark VARCHAR(255),
  create_by VARCHAR(64),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by VARCHAR(64),
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_rule (item_code, process_code, effective_from, priority)
);

CREATE TABLE piecework_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  feedback_id BIGINT NOT NULL,
  workorder_id BIGINT,
  task_id BIGINT,
  item_id BIGINT,
  item_code VARCHAR(64) NOT NULL,
  process_id BIGINT,
  process_code VARCHAR(64) NOT NULL,
  workstation_id BIGINT,
  user_name VARCHAR(64) NOT NULL,
  nick_name VARCHAR(64),
  qty_feedback DECIMAL(18,6) NOT NULL,
  qty_ok DECIMAL(18,6) NOT NULL,
  qty_ng DECIMAL(18,6) NOT NULL,
  pricing_method VARCHAR(32) NOT NULL,
  unit_price DECIMAL(18,6) NOT NULL,
  qty_priced DECIMAL(18,6) NOT NULL,
  amount DECIMAL(18,6) NOT NULL,
  status VARCHAR(16) DEFAULT 'UNSETTLED',
  settle_id BIGINT,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_feedback (feedback_id),
  INDEX idx_user_time (user_name, create_time),
  INDEX idx_status (status)
);

CREATE TABLE piecework_settlement (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  settlement_code VARCHAR(64) NOT NULL,
  period_from DATETIME NOT NULL,
  period_to DATETIME NOT NULL,
  target_type VARCHAR(16) NOT NULL DEFAULT 'USER',
  target_id VARCHAR(64) NOT NULL,                -- user_name
  target_name VARCHAR(64),
  total_qty DECIMAL(18,6) NOT NULL,
  total_amount DECIMAL(18,6) NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',    -- DRAFT/CONFIRMED/VOID
  create_by VARCHAR(64),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  confirmed_by VARCHAR(64),
  confirmed_time DATETIME,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_settle_code (settlement_code)
);

CREATE TABLE piecework_settlement_line (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  settlement_id BIGINT NOT NULL,
  record_id BIGINT NOT NULL,
  qty_priced DECIMAL(18,6) NOT NULL,
  unit_price DECIMAL(18,6) NOT NULL,
  amount DECIMAL(18,6) NOT NULL,
  feedback_id BIGINT,
  workorder_id BIGINT,
  process_code VARCHAR(64),
  FOREIGN KEY (settlement_id) REFERENCES piecework_settlement(id)
);
```

## 4. 关键集成点
- 报工执行：`ProFeedbackController.execute` -> `ProFeedbackService` 完成库存与产出后，调用新增的 `PieceworkService.createRecords(feedback)`，在同一事务内生成计件明细，失败回滚整个报工。
- 质检结果回写：在质检确认/不良判定的服务中调用 `PieceworkService.adjustByInspection(feedbackId, newQtyOk, newQtyNg)` 更新 qty_priced/amount；若已结则拒绝或要求先反结。
- 报工作废/撤销：对应服务中调用 `PieceworkService.voidByFeedback(feedbackId)`；若已结需先反结。

## 5. 接口设计（后端 REST）
- 计价规则
  - `GET /api/piece/rule` 列表/分页，支持 item/process/status 过滤
  - `POST /api/piece/rule` 新增
  - `PUT /api/piece/rule/{id}` 修改
  - `DELETE /api/piece/rule/{id}` 停用/删除（逻辑删）
- 计件明细
  - `GET /api/piece/record` 查询，过滤时间、item、process、user、status
  - `POST /api/piece/record/export` 导出 Excel
- 结算
  - `POST /api/piece/settlement` 生成结算单（入参：时间段、user 列表）
  - `PUT /api/piece/settlement/{id}/confirm` 审核/锁定
  - `PUT /api/piece/settlement/{id}/void` 作废（需检查已支付状态，若有）
  - `GET /api/piece/settlement` 列表，`GET /api/piece/settlement/{id}` 详情
  - `POST /api/piece/settlement/{id}/export` 导出对账明细

### 5.1 典型入参/出参示例
- 创建计价规则 `POST /api/piece/rule`
```json
{
  "itemCode": "ITEM-001",
  "processCode": "PROC-10",
  "pricingMethod": "QUALIFIED_MINUS_NG",
  "price": 1.25,
  "ngDeductionRatio": 1.0,
  "effectiveFrom": "2025-01-01 00:00:00",
  "effectiveTo": null,
  "priority": 10,
  "status": 1
}
```
- 报工后生成计件记录（service 内部调用返回值示例）
```json
{
  "recordId": 1001,
  "feedbackId": 5001,
  "itemCode": "ITEM-001",
  "processCode": "PROC-10",
  "qtyOk": 100,
  "qtyNg": 5,
  "pricingMethod": "QUALIFIED_MINUS_NG",
  "unitPrice": 1.25,
  "qtyPriced": 95,
  "amount": 118.75,
  "status": "UNSETTLED"
}
```
- 生成结算单 `POST /api/piece/settlement`
```json
{
  "periodFrom": "2025-02-01 00:00:00",
  "periodTo": "2025-02-29 23:59:59",
  "userNames": ["workerA","workerB"]
}
```
返回：
```json
{
  "settlementId": 2001,
  "settlementCode": "PSET-202502-0001",
  "totalQty": 1234.56,
  "totalAmount": 1543.20,
  "status": "DRAFT"
}
```

## 6. 前端改动（mes-web）
- 菜单/权限：`mes:pay:piece:rule`, `mes:pay:piece:record`, `mes:pay:piece:settlement`
- 页面：
  - 计价规则维护：增删改查，支持生效期和优先级。
  - 计件明细：列表/过滤/导出，展示报工单、产品、工序、合格/不良、计价数量、金额、状态。
  - 结算单：生成向导（时间段+人员），详情页（行明细、合计、导出、确认/作废）。
- 报工界面：展示匹配到的单价与预计金额（只读）。

## 7. 权限与审计
- 新增权限点与菜单控制。
- 关键操作记录审计日志：规则新增/修改、结算确认/作废、反结算。
- 导出操作受权限控制。

## 8. 事务与一致性
- 报工与计件明细生成同事务，确保一致性。
- 质检回写与计件调整同事务；若已结算则拒绝调整或要求先反结。
- 结算确认后行锁定，禁止修改/删除对应明细。

## 9. 验证与测试要点
- 规则匹配：无规则/多规则优先级覆盖；有效期切换。
- 计价方式：QUALIFIED、TOTAL、QUALIFIED_MINUS_NG 的数量与金额计算。
- 不良扣款：质检后不良数变更的扣减与金额更新。
- 作废场景：报工作废、已结与未结的处理差异。
- 结算：边界时间、重复生成、反结后重结。
- 导出：过滤条件与数据一致性。

## 10. 迭代展望（非本次范围）
- 多人分摊、班组维度。
- 与 HR 主数据/考勤系统对接，增加员工成本中心。
- 与财务/薪资系统对接的支付状态与对账。

## 11. 实施步骤（推荐顺序）
1) 建表：piece_rate_rule / piecework_record / piecework_settlement / piecework_settlement_line。  
2) 后端：
   - 新增领域对象/Mapper/Service/Controller（模块 `mes-pay` 或 `mes-piece` 形式）；
   - 在 `ProFeedbackService.execute` 完成库存处理后调用 `PieceworkService.createRecords`；
   - 补质检回写、报工作废的计件调整/作废逻辑；
   - 结算生成、确认、作废、导出接口。  
3) 前端：菜单与页面（规则、明细、结算），报工页展示单价与预计金额。  
4) 权限：新增 `mes:pay:piece:*`，赋予相关角色。  
5) 验证与回归测试，灰度上线。

## 12. 异常与校验
- 报工计价缺少匹配规则：默认阻断并提示“缺少计件规则”，或配置全局开关允许使用默认单价 0 记录。
- 已结算的计件记录禁止修改；质检调整需先反结或拒绝。
- 质检回写导致金额为负时，qty_priced 取 0，amount 取 0。
- 结算生成时若有状态 `VOID` 或已结记录重复加入需过滤。

