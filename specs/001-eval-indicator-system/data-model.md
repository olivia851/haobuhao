# Data Model: 001-eval-indicator-system

**Phase**: 1 - Design & Contracts
**Date**: 2026-03-23
**Database**: H2 (dev, MySQL mode) / TiDB (prod, MySQL compatible)

---

## Entity Relationship Overview

```
EvaluatedSystem 1──N IndicatorData N──1 IndicatorDefinition
       │                   │
       │                   │
EvaluationPeriod 1────N IndicatorData
       │
       └───────────N ScoreResult

WeightConfig (singleton per dimension/indicator)
       │
       └───────────N WeightChangeLog (audit trail)
```

---

## Entities

### 1. evaluated_system (被评价系统)

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| name | VARCHAR(100) | NOT NULL, UNIQUE | 系统名称 |
| description | VARCHAR(500) | | 系统描述 |
| created_at | DATETIME | NOT NULL, DEFAULT NOW() | 创建时间 |
| updated_at | DATETIME | NOT NULL, DEFAULT NOW() | 更新时间 |

### 2. evaluation_period (评价期次)

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| name | VARCHAR(50) | NOT NULL, UNIQUE | 期次名称，如 "2026-Q1" |
| start_date | DATE | | 期次起始日期 |
| end_date | DATE | | 期次结束日期 |
| created_at | DATETIME | NOT NULL, DEFAULT NOW() | 创建时间 |

### 3. indicator_definition (指标定义)

预置 31 条记录，系统初始化时导入。

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| name | VARCHAR(100) | NOT NULL | 指标名称 |
| dimension | VARCHAR(20) | NOT NULL | 所属维度: 安全/稳定/实用/好用/智能 |
| category | VARCHAR(50) | NOT NULL | 所属类别（大类） |
| sub_category | VARCHAR(50) | | 所属小类 |
| formula_desc | VARCHAR(500) | | 计算公式说明 |
| unit | VARCHAR(30) | | 单位 |
| polarity | VARCHAR(10) | NOT NULL | 指标性质: POSITIVE/NEGATIVE/NEUTRAL |
| data_source | VARCHAR(200) | | 数据来源说明 |
| sort_order | INT | NOT NULL, DEFAULT 0 | 排序序号 |
| qualitative_options | VARCHAR(500) | | 定性指标的预定义选项（JSON 数组，如 `["已完成","未完成"]`） |

**Validation Rules**:
- `dimension` 枚举：安全, 稳定, 实用, 好用, 智能
- `polarity` 枚举：POSITIVE（正向）, NEGATIVE（负向）, NEUTRAL（"/"定性指标）
- NEUTRAL 类型指标的 `qualitative_options` 不可为空

### 4. indicator_data (指标数据)

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| system_id | BIGINT | NOT NULL, FK -> evaluated_system.id | 被评价系统 |
| period_id | BIGINT | NOT NULL, FK -> evaluation_period.id | 评价期次 |
| indicator_id | BIGINT | NOT NULL, FK -> indicator_definition.id | 指标定义 |
| actual_value | DECIMAL(10,4) | | 实际值（定量指标） |
| qualitative_value | VARCHAR(100) | | 定性指标值（下拉选择结果） |
| created_at | DATETIME | NOT NULL, DEFAULT NOW() | 创建时间 |
| updated_at | DATETIME | NOT NULL, DEFAULT NOW() | 更新时间 |

**Unique Constraint**: `(system_id, period_id, indicator_id)`

**Validation Rules**:
- 定量指标（polarity=POSITIVE/NEGATIVE）的 `actual_value` 不可为空
- 定性指标（polarity=NEUTRAL）的 `qualitative_value` 不可为空
- `actual_value` 和 `qualitative_value` 互斥（同一条记录只填一个）

### 5. weight_config (权重配置)

存储当前生效的维度权重和指标权重。版本追踪由 `weight_change_log` 统一管理。

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| target_type | VARCHAR(20) | NOT NULL | 权重目标类型: DIMENSION / INDICATOR |
| target_id | VARCHAR(50) | NOT NULL | 目标标识：维度名 或 indicator_definition.id |
| weight | DECIMAL(5,4) | NOT NULL | 权重值，如 0.2000 表示 20% |
| updated_at | DATETIME | NOT NULL, DEFAULT NOW() | 最近更新时间 |

**Unique Constraint**: `(target_type, target_id)`

**Validation Rules**:
- 同一 `target_type` 下所有 `weight` 之和必须等于 1.0000
- `weight` 必须 > 0 且 <= 1

**初始化数据**:
- 5 条 DIMENSION 记录（安全/稳定/实用/好用/智能），各 0.2000
- 31 条 INDICATOR 记录，同维度内等权重

### 6. weight_change_log (权重变更日志)

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| target_type | VARCHAR(20) | NOT NULL | 权重目标类型: DIMENSION / INDICATOR |
| target_id | VARCHAR(50) | NOT NULL | 目标标识 |
| old_weight | DECIMAL(5,4) | NOT NULL | 修改前权重 |
| new_weight | DECIMAL(5,4) | NOT NULL | 修改后权重 |
| version | INT | NOT NULL | 修改后的版本号 |
| changed_by | VARCHAR(50) | NOT NULL | 修改人 |
| changed_at | DATETIME | NOT NULL, DEFAULT NOW() | 修改时间 |

**说明**: 每次调用权重修改接口时，Service 层在同一事务内同时写入 `weight_config`（更新）和 `weight_change_log`（新增）。

### 7. score_result (得分结果)

| Column | Type | Constraint | Description |
|--------|------|------------|-------------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| system_id | BIGINT | NOT NULL, FK -> evaluated_system.id | 被评价系统 |
| period_id | BIGINT | NOT NULL, FK -> evaluation_period.id | 评价期次 |
| indicator_id | BIGINT | | 指标 ID（指标级得分时填写） |
| dimension | VARCHAR(20) | | 维度名（维度级/总得分时填写） |
| score_type | VARCHAR(20) | NOT NULL | 得分类型: INDICATOR/DIMENSION/TOTAL |
| score | DECIMAL(6,2) | NOT NULL | 得分值 (0.00 ~ 100.00) |
| weight_version | INT | | 计算时的权重版本号（取自 weight_change_log 最新 version） |
| calculated_at | DATETIME | NOT NULL, DEFAULT NOW() | 计算时间 |

**Unique Constraint**: `(system_id, period_id, score_type, indicator_id, dimension)`

**Score Types**:
- `INDICATOR`: 单指标得分（indicator_id 有值，dimension 为空）
- `DIMENSION`: 维度加权得分（dimension 有值，indicator_id 为空）
- `TOTAL`: 总得分（indicator_id 和 dimension 均为空）

---

## Index Recommendations

```sql
-- indicator_data: 按系统+期次快速查询录入数据
CREATE INDEX idx_indicator_data_sys_period ON indicator_data(system_id, period_id);

-- indicator_data: 按指标+期次查询（Min-Max 计算需要）
CREATE INDEX idx_indicator_data_ind_period ON indicator_data(indicator_id, period_id);

-- score_result: 按系统+期次查询得分
CREATE INDEX idx_score_result_sys_period ON score_result(system_id, period_id);

-- weight_change_log: 按目标查询变更历史
CREATE INDEX idx_weight_log_target ON weight_change_log(target_type, target_id);
```

---

## State Transitions

### Indicator Data Lifecycle

```
[空] --录入保存--> [已录入] --触发计算--> [已计算]
                       |
                  修改后重新保存 --触发重算--> [已计算]
```

保存指标数据时自动触发该期次所有系统的得分重算（因 Min-Max 的极值可能变化）。

### Weight Config Lifecycle

```
[等权重(v1)] --管理员修改--> [自定义权重(v2)] --再次修改--> [自定义权重(v3)]
     |                           |                              |
     └── log(v1->v2)             └── log(v2->v3)                └── ...
```

每次修改写入 `weight_change_log`，版本号递增。修改后触发当前期次的得分重算。
