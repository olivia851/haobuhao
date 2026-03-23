# Research: 001-eval-indicator-system

**Phase**: 0 - Outline & Research
**Status**: Complete
**Date**: 2026-03-23

---

## R-001: Spring Boot 版本选择

- **Decision**: Spring Boot 3.2.x + JDK 17
- **Rationale**:
  - Spring Boot 2.7.x 已于 2023/12 停止主流支持，仅安全补丁
  - 3.x LTS 支持至 2026/11，覆盖项目全生命周期
  - JDK 17 已是企业标准 LTS 版本
  - MyBatis-Plus、EasyExcel 等主流库均已适配 jakarta 命名空间
- **Alternatives considered**:
  - Spring Boot 2.7.x + JDK 8：兼容性好但已停止维护，积累技术债

## R-002: ORM 框架选择

- **Decision**: MyBatis-Plus 3.5.x
- **Rationale**:
  - BaseMapper 自动生成 CRUD，减少 ~50% 模板代码
  - LambdaQueryWrapper 提供类型安全的动态查询构建
  - 完全契合分层规范（Controller -> Service -> Mapper/DAO -> Entity）
  - 对 Min-Max 聚合查询可使用自定义 XML，灵活度高
  - TiDB / H2 MySQL 模式均兼容
- **Alternatives considered**:
  - 纯 MyBatis：灵活但重复代码多，8 张表全手写 XML 效率低
  - Spring Data JPA：复杂聚合查询不如 MyBatis 灵活，与 Mapper/DAO 分层规范有歧义

## R-003: Excel 导出库

- **Decision**: EasyExcel 3.3.x (Alibaba)
- **Rationale**:
  - 流式写入，内存占用低
  - API 简洁：注解驱动 DTO 映射 + 一行代码写入
  - 项目导出规模（最多 ~7,400 行）完全胜任
- **Alternatives considered**:
  - Apache POI：功能更全但 API 繁琐，本项目不需要复杂格式

## R-004: H2 与 TiDB 兼容性策略

- **Decision**: H2 2.x MySQL 兼容模式用于本地开发，TiDB 用于生产
- **Rationale**:
  - H2 的 `MODE=MySQL` 可兼容大部分 MySQL 标准 SQL
  - MyBatis-Plus 的 SQL 生成以标准 SQL 为主，两端兼容
  - Spring Profile 切换（dev/prod）即可，代码层无需改动
- **Constraints**:
  - SQL 必须使用 MySQL 标准语法，禁用 H2 特有函数
  - 小数字段统一使用 `DECIMAL(10,4)`，禁用 FLOAT
  - 日期字段统一使用 `DATETIME`，应用层用 `LocalDateTime`
  - JDBC URL 显式指定 `serverTimezone=Asia/Shanghai`

## R-005: 前端图表集成方案

- **Decision**: vue-echarts 6.x + ECharts 5.4.x
- **Rationale**:
  - vue-echarts 是 Apache ECharts 官方维护的 Vue 封装
  - 组件化声明式使用，data 变化自动更新图表
  - ECharts 5.x 原生支持雷达图（Radar）、多数据系列叠加
  - 与 Element UI 无冲突，组合使用成熟
- **Alternatives considered**:
  - 直接引入 ECharts API：灵活但需手动管理生命周期和响应式更新

## R-006: 连接池选择

- **Decision**: HikariCP (Spring Boot 3.x 默认)
- **Rationale**:
  - Spring Boot 3.x 默认集成，零配置
  - 性能优于 Druid（低复杂度项目无需 Druid 的监控面板）
  - 本项目用户规模 <50 人，HikariCP 默认配置即可
- **Alternatives considered**:
  - Druid：功能更丰富（SQL 监控、防火墙），但对本项目过重

## R-007: 构建工具

- **Decision**: Maven
- **Rationale**:
  - Spring Boot 生态标准构建工具
  - Spring Initializr 默认 Maven，脚手架工具支持好
  - 团队普遍熟悉
- **Alternatives considered**:
  - Gradle：构建速度更快，但学习曲线高于 Maven

## R-008: 前端构建与脚手架

- **Decision**: Vue CLI 5.x (基于 webpack)
- **Rationale**:
  - Vue2 官方推荐脚手架
  - Element UI 插件 (`vue-cli-plugin-element`) 可一键集成
  - Vuex、Vue Router 等标准插件支持
- **Alternatives considered**:
  - Vite：对 Vue2 支持需额外插件 (`vite-plugin-vue2`)，不如 Vue CLI 原生
