# Tasks: 好不好评价指标体系

**Feature**: 001-eval-indicator-system
**Generated**: 2026-03-24
**Total Tasks**: 54
**Source**: spec.md, plan.md, data-model.md, contracts/api-contracts.md, quickstart.md

---

## User Story Mapping

| Story | Name | Priority | Tasks | Depends |
|-------|------|----------|-------|---------|
| US1 | 录入指标数据 | P1 | T020-T025 | Phase 2 |
| US2 | 查看各维度得分与雷达图 | P1 | T026-T033 | US1 |
| US3 | 查看指标明细数据表 | P2 | T034-T036 | US2 |
| US4 | 管理指标权重配置 | P2 | T037-T042 | US2 |
| US5 | 管理被评价系统和评价期次 | P3 | T043-T045 | Phase 2 |

---

## Phase 1: 项目初始化

- [ ] T001 使用 Spring Initializr 初始化 Spring Boot 3.2.x 项目（Maven, JDK 17，依赖: Spring Web, H2, MySQL Driver, Lombok）至 `backend/`
- [ ] T002 在 `backend/pom.xml` 中添加 MyBatis-Plus 3.5.5 (`mybatis-plus-spring-boot3-starter`) 和 EasyExcel 3.3.3 依赖
- [ ] T003 [P] 创建 `backend/src/main/resources/application.yml`（通用配置: 端口 8080、MyBatis-Plus 驼峰映射）、`application-dev.yml`（H2 MySQL 模式: `jdbc:h2:mem:haobuhao;MODE=MySQL;DB_CLOSE_DELAY=-1`）、`application-prod.yml`（TiDB 配置占位）
- [ ] T004 [P] 使用 Vue CLI 在 `frontend/` 初始化 Vue 2 前端项目，安装依赖: element-ui, vuex@3, vue-router@3, axios, echarts, vue-echarts
- [ ] T005 [P] 基于 `req/theme.css.md` 创建 `frontend/src/styles/theme.css`（复制 CSS 变量和工具类），在 `frontend/src/main.js` 中配置全局引入
- [ ] T006 [P] 在 `frontend/src/main.js` 中全局注册 Element UI 和 vue-echarts，配置 Vue Router 和 Vuex

---

## Phase 2: 基础设施

### 数据库与实体层

- [ ] T007 创建 `backend/src/main/resources/db/schema.sql`，包含 7 张表（evaluated_system, evaluation_period, indicator_definition, indicator_data, weight_config, weight_change_log, score_result），参照 data-model.md，含索引
- [ ] T008 创建 `backend/src/main/resources/db/data.sql`，预置 31 条 indicator_definition 记录（来自 `req/指标.md`）和 36 条默认 weight_config 记录（5 个维度等权重 0.2000 + 31 个指标按维度等权重）
- [ ] T009 [P] 在 `backend/src/main/java/com/haobuhao/entity/` 下创建 7 个 Entity 类，添加 MyBatis-Plus `@TableName` 和 `@TableId` 注解: EvaluatedSystem.java, EvaluationPeriod.java, IndicatorDefinition.java, IndicatorData.java, WeightConfig.java, WeightChangeLog.java, ScoreResult.java
- [ ] T010 [P] 在 `backend/src/main/java/com/haobuhao/mapper/` 下创建 7 个 Mapper 接口，继承 `BaseMapper<T>`: EvaluatedSystemMapper.java, EvaluationPeriodMapper.java, IndicatorDefinitionMapper.java, IndicatorDataMapper.java, WeightConfigMapper.java, WeightChangeLogMapper.java, ScoreResultMapper.java

### 通用基础设施

- [ ] T011 创建 `backend/src/main/java/com/haobuhao/common/Result.java`，统一响应包装（code, message, data），提供静态工厂方法（ok, error）
- [ ] T012 创建 `backend/src/main/java/com/haobuhao/common/GlobalExceptionHandler.java`，使用 `@RestControllerAdvice` 捕获校验异常和通用异常，返回结构化 Result 业务错误信息（禁止暴露 StackTrace）
- [ ] T012a 在 `backend/pom.xml` 中添加 `spring-boot-starter-actuator` 依赖，在 `application.yml` 中配置 `management.endpoints.web.exposure.include=health,info`，暴露 GET `/actuator/health` 健康检查端点
- [ ] T012b 在 `backend/src/main/resources/logback-spring.xml` 中配置日志格式 pattern（含时间、级别、类名、消息），使用 Spring Boot 默认 logback 基础配置，不引入 JSON 格式或 traceId
- [ ] T012c 实现 `backend/src/main/java/com/haobuhao/service/SystemService.java`（仅 list 方法: selectList 返回全部系统）和 `backend/src/main/java/com/haobuhao/service/PeriodService.java`（仅 list 方法），实现 `backend/src/main/java/com/haobuhao/controller/SystemController.java` 提供 GET `/api/systems`，实现 `backend/src/main/java/com/haobuhao/controller/PeriodController.java` 提供 GET `/api/periods`
- [ ] T013 实现 `backend/src/main/java/com/haobuhao/service/AuthService.java`: 从 application.yml 配置读取账号密码、验证凭据、管理 HttpSession
- [ ] T014 实现 `backend/src/main/java/com/haobuhao/common/AuthInterceptor.java`（对所有 `/api/**` 请求检查 session，排除 `/api/auth/login`），在 `backend/src/main/java/com/haobuhao/config/WebConfig.java` 中注册拦截器
- [ ] T015 实现 `backend/src/main/java/com/haobuhao/controller/AuthController.java`，提供 POST `/api/auth/login` 和 POST `/api/auth/logout` 接口，参照 api-contracts.md

### 前端脚手架

- [ ] T016 [P] 创建 `frontend/src/api/request.js`（Axios 实例，baseURL `/api`，401 响应拦截跳转登录页，错误通过 `$message.error` 提示），创建 `frontend/src/api/auth.js` 封装 login/logout 方法
- [ ] T017 [P] 创建 `frontend/src/store/index.js` Vuex store，创建 `frontend/src/store/modules/auth.js`（state: authenticated/username, mutations, actions: login/logout）
- [ ] T018 创建 `frontend/src/components/AppLayout.vue`，使用 Element UI 布局（el-aside 侧边栏导航 + el-main 主内容区），侧边栏菜单包含全部 8 个页面入口，参照 quickstart.md
- [ ] T019 创建 `frontend/src/router/index.js`，配置 8 个页面路由 + beforeEach 导航守卫（未认证跳转 /login），创建 `frontend/src/views/Login.vue` 用户名密码登录表单（el-form + el-input）

---

## Phase 3: User Story 1 - 录入指标数据 (P1)

**Story Goal**: 管理员选择系统和期次，录入 31 项指标实际值，保存后数据持久化。
**Independent Test**: 打开录入页面 → 填写数据 → 保存 → 刷新页面确认数据已持久化。

### 后端

- [ ] T020 [US1] 创建 `backend/src/main/java/com/haobuhao/dto/IndicatorDataSaveRequest.java`（systemId, periodId, items 列表含 indicatorId/actualValue/qualitativeValue）及查询响应 DTO
- [ ] T021 [US1] 实现 `backend/src/main/java/com/haobuhao/controller/IndicatorController.java`，提供 GET `/api/indicators`（返回 31 条指标定义，支持 dimension 可选过滤），参照 api-contracts.md
- [ ] T022 [US1] 实现 `backend/src/main/java/com/haobuhao/service/IndicatorDataService.java`: 按唯一键 (system_id, period_id, indicator_id) 批量 upsert indicator_data，按 polarity 校验必填字段（定量指标 actual_value 必填，定性指标 qualitative_value 必填），校验失败返回缺失指标列表。save() 方法入口添加 INFO 日志记录 systemId、periodId 等业务上下文
- [ ] T023 [US1] 实现 `backend/src/main/java/com/haobuhao/controller/IndicatorDataController.java`，提供 GET `/api/indicator-data?systemId=&periodId=` 和 POST `/api/indicator-data`，参照 api-contracts.md。GET 需关联 indicator_definition 返回 indicatorName/dimension/polarity/unit
- [ ] T023a [US1] 为 IndicatorDataService 编写单元测试 `backend/src/test/java/com/haobuhao/service/IndicatorDataServiceTest.java`：测试批量 upsert 逻辑（新增+更新）、定量指标缺少 actual_value 校验失败、定性指标缺少 qualitative_value 校验失败、校验失败返回缺失指标列表、保存成功后验证 ScoreCalculationService.recalculate 被正确调用

### 前端

- [ ] T024 [US1] 创建 `frontend/src/api/system.js`（GET systems）、`frontend/src/api/period.js`（GET periods）、`frontend/src/api/indicator.js`（GET indicators、GET/POST indicator-data）
- [ ] T025 [US1] 实现 `frontend/src/views/DataEntry.vue`: 系统/期次下拉选择器（el-select），按维度分组的指标表格（el-table），定量指标用 el-input-number 输入 actual_value，定性指标用 el-select 下拉选择 qualitativeOptions，保存按钮带 loading 状态，校验错误提示遵循 ui_design_standards.md

---

## Phase 4: User Story 2 - 查看各维度得分与雷达图 (P1)

**Story Goal**: 基于已录入的数据，计算 Min-Max 归一化得分，展示五维度雷达图 + 部门平均对比。
**Independent Test**: 录入多个系统数据后，选择系统和期次，验证雷达图正确展示五维度得分及部门平均值。
**Depends**: US1 (需要已录入的指标数据)

### 后端

- [ ] T026 [US2] 创建 `backend/src/main/resources/mapper/IndicatorDataMapper.xml`，编写自定义 SQL：按期次查询所有系统中每项指标的 min/max actual_value，按期次查询每个维度的部门平均得分
- [ ] T027 [US2] 实现 `backend/src/main/java/com/haobuhao/service/ScoreCalculationService.java`: recalculate(periodId) 方法 - 查询该期次所有 indicator_data，按指标按系统计算 Min-Max 归一化得分（正向: (val-min)/(max-min)*100，负向: (max-val)/(max-min)*100，分母为零 → 100），缺失指标不参与加权，结合当前 weight_config 计算加权维度得分和总分，持久化所有 score_result 记录（该期次先 DELETE 再 INSERT）；recalculateAll() 方法 - 查询所有有 indicator_data 的期次 ID，逐个调用 recalculate(periodId)。方法入口添加 INFO 日志记录 periodId 等业务上下文
- [ ] T028 [US2] 为 ScoreCalculationService 编写单元测试 `backend/src/test/java/com/haobuhao/service/ScoreCalculationServiceTest.java`：测试正向指标归一化、负向指标归一化、分母为零边界情况（max=min → 得分 100）、加权维度得分聚合、中性指标排除计算
- [ ] T029 [US2] 将 ScoreCalculationService.recalculate(periodId) 挂接到 IndicatorDataService.save() —— 批量 upsert 成功后，触发该期次的重新计算
- [ ] T030 [US2] 创建 `backend/src/main/java/com/haobuhao/dto/RadarChartResponse.java`（systemName, periodName, totalScore, dimensions 列表含 name/score/departmentAvg），在 `backend/src/main/java/com/haobuhao/controller/ScoreController.java` 中实现 GET `/api/scores/radar?systemId=&periodId=`

### 前端

- [ ] T031 [US2] 创建 `frontend/src/api/score.js`，封装 getRadarData(systemId, periodId) 方法
- [ ] T032 [US2] 实现 `frontend/src/components/RadarChart.vue`：vue-echarts 雷达图组件，5 轴（安全/稳定/实用/好用/智能），双系列（系统得分 + 部门平均），多边形形状，区域填充带透明度，通过 autoresize 属性实现响应式尺寸
- [ ] T033 [US2] 实现 `frontend/src/views/Dashboard.vue`：系统/期次选择器（el-select），RadarChart 组件，总分展示，维度得分列表。选择器变更时加载数据。无数据时显示 el-empty。

---

## Phase 5: User Story 3 - 查看指标明细数据表 (P2)

**Story Goal**: 按系统/维度/期次筛选查看指标明细数据表，支持 Excel 导出。
**Independent Test**: 选择筛选条件后验证表格数据完整性，点击导出验证 Excel 文件下载。
**Depends**: US2（需要已计算的得分数据）

### 后端

- [ ] T034 [US3] 创建 `backend/src/main/java/com/haobuhao/dto/ScoreDetailResponse.java`，在 ScoreController.java 中实现 GET `/api/scores/detail?systemId=&periodId=&dimension=`：返回指标级别明细（indicatorName, dimension, subCategory, unit, polarity, actualValue, qualitativeValue, score, departmentAvgScore, weight）
- [ ] T035 [US3] 使用 EasyExcel 实现 `backend/src/main/java/com/haobuhao/service/ScoreExportService.java`：创建 `backend/src/main/java/com/haobuhao/dto/IndicatorExportDTO.java` 添加 @ExcelProperty 注解，在 ScoreController 中实现 GET `/api/scores/export`，将 xlsx 写入 HttpServletResponse 并设置 Content-Disposition 响应头

### 前端

- [ ] T036 [US3] 实现 `frontend/src/views/ScoreDetail.vue`：系统/期次/维度筛选选择器（el-select），el-table 带 stripe+border 遵循 ui_design_standards.md（列: 指标名称, 小类, 原始值, 得分, 部门平均, 权重），数值列右对齐，导出 Excel 按钮调用 `/api/scores/export`（通过 window.open 或 Axios blob 触发文件下载）

---

## Phase 6: User Story 4 - 管理指标权重配置 (P2)

**Story Goal**: 查看/调整维度和指标权重，保留变更历史日志。
**Independent Test**: 修改权重后验证变更日志记录了修改时间和前后权重值，验证得分重新计算。
**Depends**: US2（权重修改触发得分重算）

### 后端

- [ ] T037 [US4] 实现 `backend/src/main/java/com/haobuhao/service/WeightService.java`：getWeights() 返回按维度/指标分组的当前配置，updateWeights(request) 校验维度权重总和=1.0 且每组指标权重总和=1.0，更新 weight_config 行，在同一事务中插入 weight_change_log 记录，触发 ScoreCalculationService.recalculateAll()，getHistory(targetType, targetId) 查询 weight_change_log。updateWeights() 方法入口添加 INFO 日志记录操作人和变更摘要
- [ ] T038 [US4] 为 WeightService 编写单元测试 `backend/src/test/java/com/haobuhao/service/WeightServiceTest.java`：测试权重总和校验（通过和失败情况）、测试变更日志创建、测试重算触发
- [ ] T039 [US4] 创建 `backend/src/main/java/com/haobuhao/dto/WeightUpdateRequest.java`，实现 `backend/src/main/java/com/haobuhao/controller/WeightController.java`，提供 GET `/api/weights`、PUT `/api/weights`、GET `/api/weights/history` 接口，参照 api-contracts.md

### 前端

- [ ] T040 [US4] 创建 `frontend/src/api/weight.js`，封装 getWeights()、updateWeights(data)、getWeightHistory(params) 方法
- [ ] T041 [US4] 实现 `frontend/src/views/WeightConfig.vue`：展示维度权重（el-table 配合可编辑 el-input-number），可展开行显示每个维度下的指标权重，实时合计校验（显示当前合计，不等于 100% 时 el-alert 警告），保存按钮带 loading 状态，保存成功触发 $message.success
- [ ] T042 [US4] 实现 `frontend/src/views/WeightHistory.vue`：el-table 展示权重变更日志（时间, 目标类型, 目标名称, 修改前, 修改后, 修改人），可选通过 el-select 按 targetType/targetId 筛选

---

## Phase 7: User Story 5 - 管理被评价系统和评价期次 (P3)

**Story Goal**: 新增/编辑被评价系统，新增评价期次。
**Independent Test**: 新增系统和期次后，在数据录入页面验证可选择到新增项。
**Depends**: 仅依赖 Phase 2（与其他 User Story 无关）

### 后端

- [ ] T043 [US5] 在 Phase 2 已有的 SystemService/PeriodService 中补充新增和编辑方法（create, update），在已有的 SystemController 中补充 POST `/api/systems` 和 PUT `/api/systems/{id}`，在已有的 PeriodController 中补充 POST `/api/periods`，参照 api-contracts.md

### 前端

- [ ] T044 [US5] 实现 `frontend/src/views/SystemManage.vue`：el-table 系统列表，"新增系统"按钮打开 el-dialog 含 name/description 表单，每行"编辑"按钮打开预填充对话框，保存调用 POST/PUT `/api/systems`
- [ ] T045 [US5] 实现 `frontend/src/views/PeriodManage.vue`：el-table 期次列表，"新增期次"按钮打开 el-dialog 含 name/startDate/endDate 表单（el-date-picker），保存调用 POST `/api/periods`

---

## Phase 8: 收尾与横切关注点

- [ ] T046 对 `frontend/src/views/` 和 `frontend/src/components/` 下所有 Vue 文件进行 UI 合规审查：验证所有颜色使用 `var(--color-*)`，所有间距使用 `var(--spacing-*)`，所有异步按钮绑定 `:loading`，所有表格带 `stripe` 和 `border`，所有空状态使用 `el-empty`，所有错误提示通过 `$message.error` 而非原生 alert，无内联样式硬编码值
- [ ] T047 验证所有 API 错误响应均使用 Result 统一包装且携带业务错误信息（`backend/src/main/java/com/haobuhao/common/GlobalExceptionHandler.java`），确保无 StackTrace 暴露给前端
- [ ] T048 性能验证：确认 20 个系统 x 31 项指标的数据保存 + 得分重算在 2 秒内完成，确认雷达图 API 响应时间在 2 秒内，确认 Dashboard 和 DataEntry 页面 LCP <= 2s
- [ ] T049 在 `backend/src/test/java/com/haobuhao/` 下创建 E2E 测试基类（SpringBootTest + 随机端口 + H2），实现关键用户旅程自动化测试：(1) 登录→录入指标数据→查询确认持久化 (2) 录入数据→获取雷达图→验证五维度得分和部门平均值 (3) 修改权重→验证变更日志→验证得分重算
- [ ] T050 前端手动冒烟测试清单（无需引入 E2E 框架），验证以下页面流程并记录通过/失败：(1) 打开登录页→输入凭据→跳转首页 (2) 进入数据录入→选择系统/期次→填写表单→保存→刷新确认数据 (3) 进入 Dashboard→选择系统/期次→雷达图渲染完成 (4) 进入权重配置→修改权重→保存→查看历史记录 (5) 进入明细页→筛选→导出 Excel

---

## 依赖关系

```
Phase 1 (初始化)
  ↓
Phase 2 (基础设施: 数据库 + 认证 + 系统/期次列表API + 前端脚手架)
  ↓
┌─────────────────┬──────────────────┐
│ Phase 3 (US1)   │ Phase 7 (US5)    │  ← 可并行执行（Phase 2 已提供 GET 列表 API）
│ 录入指标数据     │ 系统/期次管理     │
└────────┬────────┘──────────────────┘
         ↓
  Phase 4 (US2: 得分计算 + 雷达图)
         ↓
┌─────────────────┬──────────────────┐
│ Phase 5 (US3)   │ Phase 6 (US4)    │  ← 可并行执行
│ 指标明细表       │ 权重配置         │
└─────────────────┴──────────────────┘
         ↓
  Phase 8 (收尾)
```

## 并行执行机会

**Phase 2 内部**（不同文件，无依赖）:
- T009 (实体类) + T010 (Mapper) + T011 (Result) 可并行
- T016 (Axios) + T017 (Vuex) 可并行

**跨 Phase 并行**:
- Phase 3 (US1) 和 Phase 7 (US5) 完全独立，可并行执行
- Phase 5 (US3) 和 Phase 6 (US4) 完全独立，可并行执行

**Story Phase 内部**:
- 每个 Story: 标记 [P] 的后端和前端任务在后端 API 就绪后可并行执行

## 实施策略

1. **MVP**: Phase 1 + Phase 2 + Phase 3 (US1) + Phase 4 (US2) = 可录入数据并查看雷达图，构成最小可用产品
2. **Increment 1**: Phase 5 (US3) + Phase 6 (US4) = 明细表 + 权重管理
3. **Increment 2**: Phase 7 (US5) = 系统/期次页面管理（此前可通过 data.sql 或 H2 Console 直接管理）
4. **Final**: Phase 8 = 合规审查与性能验证
