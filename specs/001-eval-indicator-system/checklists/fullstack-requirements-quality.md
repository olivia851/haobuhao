# Requirements Quality Checklist: 好不好评价指标体系 - 全栈需求完整性

**Purpose**: 验证规格说明（spec.md + api-contracts.md + data-model.md）中的需求定义是否完整、清晰、一致、可量化，确保前后端实现有足够的需求支撑
**Created**: 2026-03-24
**Feature**: [spec.md](../spec.md)
**Depth**: Standard
**Audience**: Reviewer (PR/Release Gate)
**Focus Areas**: 功能需求覆盖、API 契约一致性、前后端数据映射、边界场景定义

---

## Requirement Completeness (需求完整性)

- [ ] CHK001 - 是否为 Excel 数据导入功能定义了明确的需求项？当前 FR-006 仅提及"导出"，但数据录入页面已实现导入功能。 [Gap, Spec §FR-006]
- [ ] CHK002 - 是否为导入模板下载功能定义了独立的需求项（模板格式、包含哪些列、用户操作流程）？ [Gap]
- [ ] CHK003 - FR-001 提到"31 项指标实际值"，但数据库实际初始化 30 条记录（跳过编号 7），spec 中是否明确标注了实际指标数量与编号规则？ [Clarity, Spec §FR-001]
- [ ] CHK004 - FR-010 要求"查看历史各期次的得分数据"且包含"当时使用的权重配置"，但需求中是否定义了得分快照与权重版本的关联机制？ [Completeness, Spec §FR-010]
- [ ] CHK005 - 是否定义了系统删除和期次删除的需求？FR-008 仅提到"增、改"，是否明确排除了删除功能？ [Clarity, Spec §FR-008]
- [ ] CHK006 - 是否为权重配置页面的指标展示信息（指标名称、维度、单位、指标性质、定性选项）定义了明确的 UI 需求？ [Gap, Spec §US4]
- [ ] CHK007 - 是否定义了指标数据批量录入（Excel 导入）的验证错误反馈格式和内容？ [Gap]

## Requirement Clarity (需求清晰度)

- [ ] CHK008 - FR-002 中"任一系统数据变更时，必须重新计算该期次所有系统的得分"——是否明确了"所有系统"包含当前期次下有数据的系统，还是包含所有注册系统？ [Ambiguity, Spec §FR-002]
- [ ] CHK009 - FR-003 提到"支持等权重和自定义权重两种模式"，但需求中是否定义了模式切换的触发条件和 UI 表达方式？ [Clarity, Spec §FR-003]
- [ ] CHK010 - spec 中"指标性质"在不同语境下使用了不同表述：需求文档用"/"、数据模型用"NEUTRAL"、Excel 用"正向指标↑"——是否定义了统一的展示标准？ [Ambiguity]
- [ ] CHK011 - SC-001 "10 分钟内完成 31 项指标数据录入"——是否定义了衡量方式（手动逐条还是包含 Excel 导入）？ [Measurability, Spec §SC-001]
- [ ] CHK012 - data-model.md 定义 `weight_config` 中 weight > 0 且 <= 1，但 spec Edge Cases 仅提到"权重之和不为 100%"——是否定义了单个权重值为零时的处理规则？ [Clarity, Spec §Edge Cases]
- [ ] CHK013 - API 契约中 `GET /api/weights` 的 Response 格式（分组结构 dimensions + indicators）与实际实现（扁平 List<WeightConfig>）是否在需求层面明确定义了数据结构？ [Ambiguity, Spec §API §8]

## Requirement Consistency (需求一致性)

- [ ] CHK014 - spec 提到"31 项指标"（§FR-001），data-model.md 提到"预置 31 条记录"，但 req/指标.md 编号跳过 7（实际 30 条）——需求文档之间的指标数量是否一致？ [Conflict, Spec §FR-001 vs data-model §3]
- [ ] CHK015 - API 契约中 `PUT /api/weights` 请求体格式（dimensions + indicators 分组）与实际 WeightUpdateRequest（items 扁平列表）是否一致？ [Conflict, Spec §API §8 vs Implementation]
- [ ] CHK016 - API 契约中 `GET /api/weights` 返回分组结构（含 version 字段），但 WeightConfig 实体中无 version 字段——需求中是否定义了权重版本号的返回方式？ [Conflict, Spec §API §8 vs data-model §5]
- [ ] CHK017 - spec §Edge Cases 提到"定性指标不参与归一化得分计算"，但 data-model §4 validation rules 仅定义了 actual_value 和 qualitative_value 的互斥性——是否在需求层明确了定性指标在得分计算中的排除规则？ [Consistency, Spec §Edge Cases vs data-model §4]
- [ ] CHK018 - FR-007 要求"查看每次修改的时间和变更内容"，API 契约 §8 返回 `oldWeight/newWeight`——是否明确了"变更内容"包含哪些字段（仅权重值还是包含修改原因）？ [Clarity, Spec §FR-007]

## Acceptance Criteria Quality (验收标准质量)

- [ ] CHK019 - US3 验收场景 2 "浏览器下载包含当前筛选结果的 Excel 文件"——是否定义了 Excel 文件的列结构、格式、文件命名规则？ [Measurability, Spec §US3]
- [ ] CHK020 - SC-002 "2 秒内展示完成"——是否明确了测试条件（数据规模、网络环境、并发数）？ [Measurability, Spec §SC-002]
- [ ] CHK021 - SC-004 "格式清晰可直接用于汇报"——"清晰"和"可直接用于汇报"是否量化为具体的格式标准？ [Measurability, Spec §SC-004]
- [ ] CHK022 - US1 验收场景 3 "系统提示哪些指标缺失，不执行保存"——是否定义了缺失提示的具体格式（逐条列出 vs 概括提示）和 UI 展示方式？ [Clarity, Spec §US1]
- [ ] CHK023 - US4 验收场景 2 "所有受影响的得分在 2 秒内重新计算"——"所有受影响"的范围是否明确（仅当前期次 vs 所有期次）？ [Ambiguity, Spec §US4]

## Scenario Coverage (场景覆盖)

- [ ] CHK024 - 是否定义了用户同时修改维度权重和指标权重时的保存策略（原子事务 vs 分步保存）？ [Gap, Recovery Flow]
- [ ] CHK025 - 是否定义了多用户并发编辑同一期次指标数据时的冲突处理？虽然 Assumptions 提到"用户规模小（<50 人）"，但是否需要乐观锁机制？ [Gap, Alternate Flow]
- [ ] CHK026 - 是否定义了 Excel 导入文件格式错误（非 xlsx、列结构不匹配、数据类型错误）时的错误处理和用户提示？ [Gap, Exception Flow]
- [ ] CHK027 - 是否定义了指标数据部分录入（如只填了 20 条指标）时的保存行为？是允许部分保存还是要求全部填写？ [Gap, Alternate Flow, Spec §US1]
- [ ] CHK028 - 是否定义了得分计算失败（如数据异常）时的回滚和用户通知策略？ [Gap, Recovery Flow]
- [ ] CHK029 - 是否定义了登录会话过期的时间和过期后的用户体验（自动重定向 vs 提示信息）？ [Gap, Spec §FR-012]

## Edge Case Coverage (边界场景覆盖)

- [ ] CHK030 - 是否定义了所有系统的某指标均未录入数据时的雷达图和明细表展示行为？ [Gap, Edge Case]
- [ ] CHK031 - 是否定义了某维度下所有指标均为 NEUTRAL（定性指标）时的维度得分计算规则？ [Gap, Edge Case, Spec §Edge Cases]
- [ ] CHK032 - 是否定义了权重修改后导致已保存得分失效的处理流程（立即全量重算 vs 懒计算）？ [Clarity, Spec §FR-007]
- [ ] CHK033 - 是否定义了导入 Excel 中指标 ID 与数据库不匹配时的处理规则（跳过 vs 拒绝整批）？ [Gap, Edge Case]
- [ ] CHK034 - spec Edge Cases 提到"缺失指标不参与加权"，但是否定义了当某维度全部指标缺失时该维度得分的展示方式？ [Gap, Spec §Edge Cases]

## Non-Functional Requirements (非功能需求)

- [ ] CHK035 - SC-003 定义了"至少 20 个系统、12 个期次"的容量要求，但是否定义了对应的数据量下得分重算的性能基准？ [Completeness, Spec §SC-003]
- [ ] CHK036 - 是否定义了 Excel 文件导出/导入的最大文件大小限制和超限处理？ [Gap]
- [ ] CHK037 - 是否定义了 H2 内存数据库的数据持久化策略（应用重启后数据是否保留）和数据备份需求？ [Gap, Assumption]
- [ ] CHK038 - 是否定义了前端页面的浏览器兼容性需求（最低浏览器版本、移动端适配）？ [Gap]
- [ ] CHK039 - 是否定义了 API 接口的错误码体系（当前仅在 api-contracts.md 中提到 200/400/401/500）和业务级错误码？ [Completeness, Spec §API §Common]

## Dependencies & Assumptions (依赖与假设)

- [ ] CHK040 - Assumptions 中"31 项指标定义在系统初始化时预置，暂不提供页面级别的指标增删功能"——是否明确了未来迭代的指标管理需求边界？ [Assumption, Spec §Assumptions]
- [ ] CHK041 - Assumptions 中"H2 内存数据库"用于开发——是否定义了从 H2 迁移到 TiDB 时的数据迁移方案和兼容性验证需求？ [Dependency, Spec §Assumptions]
- [ ] CHK042 - 是否定义了 EasyExcel 版本与 Spring Boot 3.2.x 的兼容性约束？ [Dependency, plan.md §Technical Context]

---

## Summary

| Dimension | Count |
|-----------|-------|
| Requirement Completeness | 7 |
| Requirement Clarity | 6 |
| Requirement Consistency | 5 |
| Acceptance Criteria Quality | 5 |
| Scenario Coverage | 6 |
| Edge Case Coverage | 5 |
| Non-Functional Requirements | 5 |
| Dependencies & Assumptions | 3 |
| **Total** | **42** |

**Traceability**: 38/42 items (90%) include spec section or gap markers.
