# Implementation Plan: 好不好评价指标体系

**Feature Branch**: `001-eval-indicator-system`
**Spec**: [spec.md](./spec.md)
**Date**: 2026-03-23
**Status**: Phase 2 Planning Complete

---

## Technical Context

| Item | Decision | Reference |
|------|----------|-----------|
| **Backend Framework** | Spring Boot 3.2.x + JDK 17 | req/tech_stack.md, R-001 |
| **ORM** | MyBatis-Plus 3.5.x | R-002 |
| **Build Tool** | Maven 3.8+ | R-007 |
| **Frontend Framework** | Vue 2.x + Vuex 3.x + Vue Router 3.x | req/tech_stack.md |
| **UI Component Library** | Element UI 2.15.x | Constitution II |
| **Chart Library** | ECharts 5.4.x + vue-echarts 6.x | R-005 |
| **Excel Export** | EasyExcel 3.3.x | R-003 |
| **Dev Database** | H2 2.x (MODE=MySQL) | R-004 |
| **Prod Database** | TiDB (MySQL compatible) | req/tech_stack.md |
| **Connection Pool** | HikariCP (Spring Boot default) | R-006 |
| **Frontend Build** | Vue CLI 5.x | R-008 |
| **Architecture** | Controller -> Service -> Mapper/DAO -> Entity | Constitution II |

---

## Constitution Check

| # | Principle | Status | Notes |
|---|-----------|--------|-------|
| I | 质量内建与可测试性 | PASS | Service 层与基础设施解耦，ScoreCalculationService 可独立单元测试；核心业务层覆盖率目标 >=80% |
| II | 架构一致性与技术治理 | PASS | 严格遵守 Spring Boot + Vue2 + TiDB 技术栈白名单；标准四层分层架构 |
| III | 代码与协作规范 | PASS | 全部 API 有契约定义；统一 Result 包装；全局异常处理；业务错误码 |
| IV | 系统可观测性 | PASS | Spring Boot Actuator 健康检查；SLF4J 日志规范；关键操作记录上下文 |
| V | 用户体验与交互卓越 | PASS | 遵守 req/ui_design_standards.md + req/theme.css.md；表单实时校验；异步按钮 Loading 态 |
| VI | 治理与修订 | PASS | 所有决策可追溯至 spec 和 research |

**[TECH_STACK_VIOLATION]**: None detected.

---

## Gate Evaluation

| Gate | Criteria | Result |
|------|----------|--------|
| G-001 | 所有 NEEDS CLARIFICATION 已解决 | PASS - research.md 8 项全部决策完成 |
| G-002 | 技术栈与 Constitution II 白名单一致 | PASS |
| G-003 | 数据模型覆盖 spec 全部 Key Entities | PASS - 7 表对应 7 实体 |
| G-004 | API 契约覆盖 spec 全部 FR | PASS - 12 项 FR 全覆盖 |
| G-005 | 无未解决的架构风险 | PASS |

---

## Phase 0 Artifacts

| Artifact | Path | Status |
|----------|------|--------|
| research.md | [research.md](./research.md) | Complete (8 decisions) |

---

## Phase 1 Artifacts

| Artifact | Path | Status |
|----------|------|--------|
| data-model.md | [data-model.md](./data-model.md) | Complete (7 tables) |
| API contracts | [contracts/api-contracts.md](./contracts/api-contracts.md) | Complete (8 API groups, 15 endpoints) |
| quickstart.md | [quickstart.md](./quickstart.md) | Complete |

---

## Phase 2: Implementation Tasks

### Task Group 1 - Backend Scaffold (P0)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-001 | 使用 Spring Initializr 初始化 backend 项目 (Spring Boot 3.2.x, Maven, JDK 17) | `backend/pom.xml`, `HaobuhaoApplication.java` | - |
| T-002 | 添加 MyBatis-Plus、EasyExcel、H2、MySQL Driver 依赖 | `backend/pom.xml` | T-001 |
| T-003 | 配置 application.yml / application-dev.yml / application-prod.yml | `backend/src/main/resources/` | T-001 |
| T-004 | 创建 schema.sql 建表脚本 (7 tables) | `backend/src/main/resources/db/schema.sql` | T-002 |
| T-005 | 创建 data.sql 初始化数据 (31 指标定义 + 默认等权重) | `backend/src/main/resources/db/data.sql` | T-004 |
| T-006 | 创建统一响应包装 Result.java + GlobalExceptionHandler | `backend/.../common/` | T-001 |

### Task Group 2 - Entity & Mapper Layer (P0)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-007 | 创建 7 个 Entity 类 (MyBatis-Plus @TableName 注解) | `backend/.../entity/*.java` | T-004 |
| T-008 | 创建 7 个 Mapper 接口 (extends BaseMapper) | `backend/.../mapper/*.java` | T-007 |
| T-009 | 创建 IndicatorDataMapper.xml (Min-Max 聚合查询) | `backend/.../resources/mapper/` | T-008 |

### Task Group 3 - Core Business Logic (P1)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-010 | 实现 AuthService (配置文件读取账号、Session 管理) | `backend/.../service/AuthService.java` | T-006 |
| T-011 | 实现 AuthInterceptor (拦截未登录请求) | `backend/.../common/AuthInterceptor.java` | T-010 |
| T-012 | 实现 SystemService (CRUD) | `backend/.../service/SystemService.java` | T-008 |
| T-013 | 实现 PeriodService (CRUD) | `backend/.../service/PeriodService.java` | T-008 |
| T-014 | 实现 IndicatorDataService (批量保存 + 必填校验) | `backend/.../service/IndicatorDataService.java` | T-008 |
| T-015 | 实现 ScoreCalculationService (Min-Max 归一化 + 加权计算) | `backend/.../service/ScoreCalculationService.java` | T-009 |
| T-016 | 实现 WeightService (权重更新 + 变更日志 + 触发重算) | `backend/.../service/WeightService.java` | T-008, T-015 |
| T-017 | 实现 ScoreExportService (EasyExcel 导出) | `backend/.../service/ScoreExportService.java` | T-015 |

### Task Group 4 - Controller Layer (P1)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-018 | 创建 DTO 类 (Request/Response) | `backend/.../dto/*.java` | T-007 |
| T-019 | 实现 AuthController (login/logout) | `backend/.../controller/AuthController.java` | T-010, T-018 |
| T-020 | 实现 SystemController + PeriodController | `backend/.../controller/` | T-012, T-013, T-018 |
| T-021 | 实现 IndicatorController (查询指标定义) | `backend/.../controller/IndicatorController.java` | T-018 |
| T-022 | 实现 IndicatorDataController (录入/查询) | `backend/.../controller/IndicatorDataController.java` | T-014, T-018 |
| T-023 | 实现 ScoreController (radar/detail/export) | `backend/.../controller/ScoreController.java` | T-015, T-017, T-018 |
| T-024 | 实现 WeightController (config/history) | `backend/.../controller/WeightController.java` | T-016, T-018 |

### Task Group 5 - Backend Testing (P1)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-025 | ScoreCalculationService 单元测试 (正向/负向/除零/加权) | `backend/.../test/` | T-015 |
| T-026 | WeightService 单元测试 (更新/校验/日志) | `backend/.../test/` | T-016 |
| T-027 | IndicatorDataController 集成测试 (保存+计算流程) | `backend/.../test/` | T-022 |
| T-028 | 全 API 冒烟测试 (H2 环境) | `backend/.../test/` | T-019 ~ T-024 |

### Task Group 6 - Frontend Scaffold (P0)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-029 | Vue CLI 初始化前端项目 + 安装依赖 (Element UI, ECharts, Vuex, Axios) | `frontend/` | - |
| T-030 | 配置 theme.css (从 req/theme.css.md 转换) + 全局引入 | `frontend/src/styles/theme.css` | T-029 |
| T-031 | 配置 Element UI 全局注册 + vue-echarts 注册 | `frontend/src/main.js` | T-029 |
| T-032 | 创建 AppLayout.vue (侧边栏导航 + 顶栏) | `frontend/src/components/AppLayout.vue` | T-030 |
| T-033 | 配置 Vue Router (8 个页面路由 + 登录守卫) | `frontend/src/router/index.js` | T-032 |
| T-034 | 创建 Axios 实例 + API 封装层 | `frontend/src/api/` | T-029 |
| T-035 | 配置 Vuex Store (auth + evaluation modules) | `frontend/src/store/` | T-029 |

### Task Group 7 - Frontend Pages: P1 (Data Entry + Radar)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-036 | 实现 Login.vue (用户名密码登录表单) | `frontend/src/views/Login.vue` | T-034 |
| T-037 | 实现 Dashboard.vue (系统/期次选择 + 雷达图展示 + 总得分) | `frontend/src/views/Dashboard.vue` | T-031, T-034 |
| T-038 | 实现 RadarChart.vue 组件 (vue-echarts 雷达图，双线对比) | `frontend/src/components/RadarChart.vue` | T-031 |
| T-039 | 实现 DataEntry.vue (系统/期次选择 + 31 指标录入表单 + 保存) | `frontend/src/views/DataEntry.vue` | T-034 |

### Task Group 8 - Frontend Pages: P2 (Detail + Weight)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-040 | 实现 ScoreDetail.vue (筛选条件 + 指标明细数据表 + Excel 导出按钮) | `frontend/src/views/ScoreDetail.vue` | T-034 |
| T-041 | 实现 WeightConfig.vue (维度权重 + 指标权重编辑表单 + 合计校验) | `frontend/src/views/WeightConfig.vue` | T-034 |
| T-042 | 实现 WeightHistory.vue (权重变更日志列表) | `frontend/src/views/WeightHistory.vue` | T-034 |

### Task Group 9 - Frontend Pages: P3 (System Management)

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-043 | 实现 SystemManage.vue (系统列表 + 新增/编辑对话框) | `frontend/src/views/SystemManage.vue` | T-034 |
| T-044 | 实现 PeriodManage.vue (期次列表 + 新增对话框) | `frontend/src/views/PeriodManage.vue` | T-034 |

### Task Group 10 - Integration & Polish

| # | Task | Files | Depends |
|---|------|-------|---------|
| T-045 | 前后端联调：登录流程 | - | T-019, T-036 |
| T-046 | 前后端联调：数据录入 -> 得分计算 -> 雷达图展示 | - | T-022, T-023, T-037, T-039 |
| T-047 | 前后端联调：权重修改 -> 重算 -> 变更日志 | - | T-024, T-041, T-042 |
| T-048 | 前后端联调：Excel 导出功能 | - | T-023, T-040 |
| T-049 | UI 合规审查 (theme.css 变量引用、禁硬编码、表单校验反馈) | `frontend/src/` | T-036 ~ T-044 |
| T-050 | 性能验证：关键 API <=2s、页面 LCP <=2s | - | T-045 ~ T-048 |

---

## Implementation Order (Dependency Graph)

```
Phase A (Scaffold, parallel):
  Backend:  T-001 → T-002 → T-003 → T-004 → T-005 → T-006
  Frontend: T-029 → T-030 → T-031 → T-032 → T-033 → T-034 → T-035

Phase B (Data Layer):
  T-007 → T-008 → T-009

Phase C (Core Logic):
  T-010 → T-011
  T-012, T-013 (parallel)
  T-014 → T-015 → T-016, T-017

Phase D (Controllers):
  T-018 → T-019 ~ T-024 (parallel)

Phase E (Backend Tests):
  T-025, T-026, T-027 (parallel) → T-028

Phase F (Frontend Pages):
  T-036 → T-037, T-038, T-039 (parallel)
  → T-040, T-041, T-042 (parallel)
  → T-043, T-044 (parallel)

Phase G (Integration):
  T-045 → T-046 → T-047 → T-048 → T-049 → T-050
```

---

## Risk Register

| Risk | Impact | Likelihood | Mitigation |
|------|--------|------------|------------|
| H2 与 TiDB SQL 方言差异 | Medium | Low | 仅使用 MySQL 标准 SQL，禁用 H2 特有函数 |
| Min-Max 计算精度问题 | Medium | Low | 使用 DECIMAL(10,4) 存储，BigDecimal 计算 |
| ECharts 雷达图定制需求 | Low | Low | ECharts 5.x 雷达图功能成熟，文档充分 |
| 前后端联调接口不一致 | Medium | Medium | 严格按 api-contracts.md 开发，提前定义 DTO |
| 权重修改触发全量重算性能 | Low | Low | 最多 20 系统 * 31 指标 = 620 条计算，2s 内可完成 |