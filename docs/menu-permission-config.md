# 计件工资模块菜单权限配置说明

## 一、配置方式

本系统支持两种配置方式：
1. **SQL脚本方式**（推荐）：直接执行SQL脚本快速创建菜单和权限
2. **系统界面方式**：通过系统管理后台手动配置

## 二、SQL脚本配置（推荐）

### 2.1 执行SQL脚本

执行以下SQL脚本，将自动创建计件工资模块的所有菜单和权限：

```sql
-- ============================================
-- 计件工资模块菜单权限配置SQL
-- 执行时间: 2025-12-11
-- ============================================

-- 1. 创建主菜单：计件工资管理
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计件工资管理', 0, 6, 'pay', NULL, 1, 0, 'M', '0', '0', '', 'money', 'admin', sysdate(), '计件工资管理目录');

-- 获取刚插入的主菜单ID（假设为 @parent_id，实际执行时需替换为真实ID）
SET @parent_id = LAST_INSERT_ID();

-- 2. 创建子菜单：计价规则管理
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计价规则', @parent_id, 1, 'pieceRule', 'mes/pay/pieceRule/index', 1, 0, 'C', '0', '0', 'mes:pay:piece:rule:list', 'edit', 'admin', sysdate(), '计价规则管理菜单');

SET @menu_id_rule = LAST_INSERT_ID();

-- 3. 创建子菜单：计件明细
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计件明细', @parent_id, 2, 'pieceRecord', 'mes/pay/pieceRecord/index', 1, 0, 'C', '0', '0', 'mes:pay:piece:record:list', 'list', 'admin', sysdate(), '计件明细查询菜单');

SET @menu_id_record = LAST_INSERT_ID();

-- 4. 创建子菜单：结算单管理
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('结算单', @parent_id, 3, 'pieceSettlement', 'mes/pay/pieceSettlement/index', 1, 0, 'C', '0', '0', 'mes:pay:piece:settlement:list', 'money', 'admin', sysdate(), '结算单管理菜单');

SET @menu_id_settlement = LAST_INSERT_ID();

-- ============================================
-- 5. 配置按钮权限（计价规则）
-- ============================================
-- 查询权限（已包含在菜单perms中）
-- 新增权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计价规则新增', @menu_id_rule, 1, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:rule:add', '#', 'admin', sysdate(), '');

-- 修改权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计价规则修改', @menu_id_rule, 2, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:rule:edit', '#', 'admin', sysdate(), '');

-- 删除权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计价规则删除', @menu_id_rule, 3, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:rule:remove', '#', 'admin', sysdate(), '');

-- 导出权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计价规则导出', @menu_id_rule, 4, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:rule:export', '#', 'admin', sysdate(), '');

-- ============================================
-- 6. 配置按钮权限（计件明细）
-- ============================================
-- 查询权限（已包含在菜单perms中）
-- 导出权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('计件明细导出', @menu_id_record, 1, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:record:export', '#', 'admin', sysdate(), '');

-- ============================================
-- 7. 配置按钮权限（结算单）
-- ============================================
-- 查询权限（已包含在菜单perms中）
-- 新增权限（生成结算单）
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('结算单生成', @menu_id_settlement, 1, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:settlement:add', '#', 'admin', sysdate(), '');

-- 修改权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('结算单修改', @menu_id_settlement, 2, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:settlement:edit', '#', 'admin', sysdate(), '');

-- 确认权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('结算单确认', @menu_id_settlement, 3, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:settlement:confirm', '#', 'admin', sysdate(), '');

-- 作废权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('结算单作废', @menu_id_settlement, 4, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:settlement:void', '#', 'admin', sysdate(), '');

-- 导出权限
INSERT INTO sys_menu(menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES('结算单导出', @menu_id_settlement, 5, '', '', 1, 0, 'F', '0', '0', 'mes:pay:piece:settlement:export', '#', 'admin', sysdate(), '');
```

### 2.2 注意事项

1. **主菜单父ID**：如果系统中已有其他主菜单，需要调整 `parent_id` 为 `0`，`order_num` 根据实际情况调整
2. **菜单图标**：可根据实际需要修改 `icon` 字段（图标名称需在 `src/assets/icons/svg` 目录下存在）
3. **权限标识**：`perms` 字段必须与后端Controller中的 `@PreAuthorize` 注解保持一致

## 三、系统界面配置方式

### 3.1 创建主菜单

1. 登录系统管理后台
2. 进入 **系统管理** → **菜单管理**
3. 点击 **新增** 按钮
4. 填写主菜单信息：
   - **菜单名称**：计件工资管理
   - **父菜单ID**：0（顶级菜单）
   - **显示顺序**：6（根据实际情况调整）
   - **路由地址**：pay
   - **菜单类型**：目录
   - **菜单图标**：money（或选择其他图标）
   - **是否显示**：显示
   - **菜单状态**：正常
5. 点击 **确定** 保存

### 3.2 创建子菜单：计价规则管理

1. 在菜单列表中找到 **计件工资管理**，点击 **新增**
2. 填写子菜单信息：
   - **菜单名称**：计价规则
   - **父菜单ID**：选择"计件工资管理"
   - **显示顺序**：1
   - **路由地址**：pieceRule
   - **组件路径**：mes/pay/pieceRule/index
   - **菜单类型**：菜单
   - **权限标识**：mes:pay:piece:rule:list
   - **菜单图标**：edit
   - **是否显示**：显示
   - **菜单状态**：正常
3. 点击 **确定** 保存

### 3.3 创建按钮权限：计价规则

在 **计价规则** 菜单下，继续创建按钮权限：

#### 3.3.1 新增按钮
- **菜单名称**：计价规则新增
- **父菜单ID**：计价规则
- **菜单类型**：按钮
- **权限标识**：mes:pay:piece:rule:add

#### 3.3.2 修改按钮
- **菜单名称**：计价规则修改
- **父菜单类型**：按钮
- **权限标识**：mes:pay:piece:rule:edit

#### 3.3.3 删除按钮
- **菜单名称**：计价规则删除
- **菜单类型**：按钮
- **权限标识**：mes:pay:piece:rule:remove

#### 3.3.4 导出按钮
- **菜单名称**：计价规则导出
- **菜单类型**：按钮
- **权限标识**：mes:pay:piece:rule:export

### 3.4 创建子菜单：计件明细

1. 在 **计件工资管理** 下点击 **新增**
2. 填写信息：
   - **菜单名称**：计件明细
   - **父菜单ID**：计件工资管理
   - **显示顺序**：2
   - **路由地址**：pieceRecord
   - **组件路径**：mes/pay/pieceRecord/index
   - **菜单类型**：菜单
   - **权限标识**：mes:pay:piece:record:list
   - **菜单图标**：list
3. 创建按钮权限：
   - **计件明细导出**：mes:pay:piece:record:export

### 3.5 创建子菜单：结算单管理

1. 在 **计件工资管理** 下点击 **新增**
2. 填写信息：
   - **菜单名称**：结算单
   - **父菜单ID**：计件工资管理
   - **显示顺序**：3
   - **路由地址**：pieceSettlement
   - **组件路径**：mes/pay/pieceSettlement/index
   - **菜单类型**：菜单
   - **权限标识**：mes:pay:piece:settlement:list
   - **菜单图标**：money
3. 创建按钮权限：
   - **结算单生成**：mes:pay:piece:settlement:add
   - **结算单修改**：mes:pay:piece:settlement:edit
   - **结算单确认**：mes:pay:piece:settlement:confirm
   - **结算单作废**：mes:pay:piece:settlement:void
   - **结算单导出**：mes:pay:piece:settlement:export

## 四、权限标识说明

### 4.1 权限标识规范

权限标识采用三级格式：`模块:功能:操作`

- **模块**：`mes:pay:piece`（计件工资模块）
- **功能**：`rule`（规则）、`record`（明细）、`settlement`（结算）
- **操作**：`list`（查询）、`add`（新增）、`edit`（修改）、`remove`（删除）、`export`（导出）、`confirm`（确认）、`void`（作废）

### 4.2 完整权限列表

| 权限标识 | 说明 | 对应功能 |
|---------|------|---------|
| mes:pay:piece:rule:list | 计价规则查询 | 列表查询 |
| mes:pay:piece:rule:add | 计价规则新增 | 新增规则 |
| mes:pay:piece:rule:edit | 计价规则修改 | 编辑规则 |
| mes:pay:piece:rule:remove | 计价规则删除 | 删除/停用规则 |
| mes:pay:piece:rule:export | 计价规则导出 | 导出Excel |
| mes:pay:piece:record:list | 计件明细查询 | 列表查询 |
| mes:pay:piece:record:export | 计件明细导出 | 导出Excel |
| mes:pay:piece:settlement:list | 结算单查询 | 列表查询 |
| mes:pay:piece:settlement:add | 结算单生成 | 生成结算单 |
| mes:pay:piece:settlement:edit | 结算单修改 | 编辑结算单 |
| mes:pay:piece:settlement:confirm | 结算单确认 | 确认结算单 |
| mes:pay:piece:settlement:void | 结算单作废 | 作废结算单 |
| mes:pay:piece:settlement:export | 结算单导出 | 导出对账明细 |

## 五、角色权限分配

### 5.1 分配权限给角色

1. 进入 **系统管理** → **角色管理**
2. 选择需要分配权限的角色（如：管理员、财务人员等）
3. 点击 **修改** → **菜单权限**
4. 勾选 **计件工资管理** 及其所有子菜单和按钮权限
5. 点击 **确定** 保存

### 5.2 推荐角色权限配置

#### 管理员角色
- 拥有所有权限（查询、新增、修改、删除、导出、确认、作废）

#### 财务人员角色
- 计价规则：查询、导出
- 计件明细：查询、导出
- 结算单：查询、生成、确认、导出

#### 生产管理人员角色
- 计价规则：查询、新增、修改、导出
- 计件明细：查询、导出
- 结算单：查询、导出

#### 普通员工角色
- 计件明细：查询（仅查看自己的明细）

## 六、验证配置

### 6.1 验证步骤

1. **菜单显示验证**
   - 使用有权限的用户登录系统
   - 检查左侧菜单栏是否显示"计件工资管理"菜单
   - 点击菜单，检查是否能正常打开页面

2. **按钮权限验证**
   - 检查页面上的按钮是否根据权限显示/隐藏
   - 尝试无权限操作，应提示"没有访问权限"

3. **API权限验证**
   - 使用无权限用户尝试直接访问API接口
   - 应返回403禁止访问

### 6.2 常见问题

#### 问题1：菜单不显示
- **原因**：菜单未创建或用户角色未分配权限
- **解决**：检查菜单配置和角色权限分配

#### 问题2：按钮不显示
- **原因**：按钮权限未创建或未分配给角色
- **解决**：检查按钮权限配置和角色权限分配

#### 问题3：提示"没有访问权限"
- **原因**：后端Controller的权限标识与菜单配置不一致
- **解决**：检查后端代码中的 `@PreAuthorize` 注解与菜单权限标识是否一致

## 七、菜单结构图

```
计件工资管理 (pay)
├── 计价规则 (pieceRule)
│   ├── 查询 (list) - 菜单权限
│   ├── 新增 (add) - 按钮权限
│   ├── 修改 (edit) - 按钮权限
│   ├── 删除 (remove) - 按钮权限
│   └── 导出 (export) - 按钮权限
├── 计件明细 (pieceRecord)
│   ├── 查询 (list) - 菜单权限
│   └── 导出 (export) - 按钮权限
└── 结算单 (pieceSettlement)
    ├── 查询 (list) - 菜单权限
    ├── 生成 (add) - 按钮权限
    ├── 修改 (edit) - 按钮权限
    ├── 确认 (confirm) - 按钮权限
    ├── 作废 (void) - 按钮权限
    └── 导出 (export) - 按钮权限
```

## 八、后续维护

1. **新增权限**：如需新增功能权限，按照上述规范添加菜单和权限标识
2. **权限调整**：根据业务需要调整角色权限分配
3. **权限审计**：定期检查权限配置，确保权限最小化原则

---

**配置完成后，请重启应用服务以使菜单权限生效。**

