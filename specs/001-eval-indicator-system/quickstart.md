# Quickstart: 001-eval-indicator-system

**Phase**: 1 - Design & Contracts
**Date**: 2026-03-23

---

## Prerequisites

| Tool | Version | Purpose |
|------|---------|---------|
| JDK | 17+ | Spring Boot 3.x runtime |
| Maven | 3.8+ | Build & dependency management |
| Node.js | 16+ | Frontend build |
| npm | 8+ | Frontend package management |

---

## Project Structure

```
haobuhao/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/haobuhao/
│       │   │   ├── HaobuhaoApplication.java
│       │   │   ├── config/              # 配置类
│       │   │   │   └── WebConfig.java
│       │   │   ├── controller/          # Controller 层
│       │   │   │   ├── AuthController.java
│       │   │   │   ├── SystemController.java
│       │   │   │   ├── PeriodController.java
│       │   │   │   ├── IndicatorController.java
│       │   │   │   ├── IndicatorDataController.java
│       │   │   │   ├── ScoreController.java
│       │   │   │   └── WeightController.java
│       │   │   ├── service/             # Service 层
│       │   │   │   ├── AuthService.java
│       │   │   │   ├── SystemService.java
│       │   │   │   ├── PeriodService.java
│       │   │   │   ├── IndicatorDataService.java
│       │   │   │   ├── ScoreCalculationService.java
│       │   │   │   ├── ScoreExportService.java
│       │   │   │   └── WeightService.java
│       │   │   ├── mapper/              # Mapper/DAO 层
│       │   │   │   ├── EvaluatedSystemMapper.java
│       │   │   │   ├── EvaluationPeriodMapper.java
│       │   │   │   ├── IndicatorDefinitionMapper.java
│       │   │   │   ├── IndicatorDataMapper.java
│       │   │   │   ├── WeightConfigMapper.java
│       │   │   │   ├── WeightChangeLogMapper.java
│       │   │   │   └── ScoreResultMapper.java
│       │   │   ├── entity/              # Entity 层
│       │   │   │   ├── EvaluatedSystem.java
│       │   │   │   ├── EvaluationPeriod.java
│       │   │   │   ├── IndicatorDefinition.java
│       │   │   │   ├── IndicatorData.java
│       │   │   │   ├── WeightConfig.java
│       │   │   │   ├── WeightChangeLog.java
│       │   │   │   └── ScoreResult.java
│       │   │   ├── dto/                 # DTO (请求/响应对象)
│       │   │   │   ├── LoginRequest.java
│       │   │   │   ├── IndicatorDataSaveRequest.java
│       │   │   │   ├── WeightUpdateRequest.java
│       │   │   │   ├── RadarChartResponse.java
│       │   │   │   ├── ScoreDetailResponse.java
│       │   │   │   └── IndicatorExportDTO.java
│       │   │   └── common/              # 通用组件
│       │   │       ├── Result.java          # 统一响应包装
│       │   │       ├── GlobalExceptionHandler.java
│       │   │       └── AuthInterceptor.java
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── application-dev.yml     # H2 配置
│       │       ├── application-prod.yml    # TiDB 配置
│       │       ├── mapper/                 # MyBatis XML
│       │       │   └── IndicatorDataMapper.xml
│       │       └── db/
│       │           ├── schema.sql          # 建表 DDL
│       │           └── data.sql            # 初始化数据 (31 指标 + 默认权重)
│       └── test/
│           └── java/com/haobuhao/
│               ├── service/
│               │   └── ScoreCalculationServiceTest.java
│               └── controller/
│                   └── IndicatorDataControllerTest.java
│
├── frontend/                         # Vue2 前端
│   ├── package.json
│   ├── vue.config.js
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/
│       │   └── index.js
│       ├── store/                    # Vuex
│       │   ├── index.js
│       │   └── modules/
│       │       ├── auth.js
│       │       └── evaluation.js
│       ├── styles/
│       │   └── theme.css             # 从 req/theme.css.md 生成
│       ├── api/                      # API 调用封装
│       │   ├── request.js            # Axios 实例
│       │   ├── auth.js
│       │   ├── system.js
│       │   ├── indicator.js
│       │   ├── score.js
│       │   └── weight.js
│       ├── views/
│       │   ├── Login.vue
│       │   ├── Dashboard.vue         # 雷达图主页
│       │   ├── DataEntry.vue         # 指标数据录入
│       │   ├── ScoreDetail.vue       # 指标明细数据表
│       │   ├── WeightConfig.vue      # 权重配置
│       │   ├── WeightHistory.vue     # 权重变更历史
│       │   ├── SystemManage.vue      # 系统管理
│       │   └── PeriodManage.vue      # 期次管理
│       └── components/
│           ├── RadarChart.vue        # 雷达图组件
│           └── AppLayout.vue         # 页面布局
│
├── req/                              # 只读参考文档 (严禁修改)
├── specs/                            # 设计文档
└── .specify/                         # 项目治理
```

---

## Backend Quick Start

### 1. Initialize Spring Boot Project

Use [Spring Initializr](https://start.spring.io/) with:
- **Spring Boot**: 3.2.x
- **Java**: 17
- **Build**: Maven
- **Dependencies**:
  - Spring Web
  - H2 Database
  - MySQL Driver (for TiDB)
  - Lombok

Add to `pom.xml` manually:
```xml
<!-- MyBatis-Plus -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
    <version>3.5.5</version>
</dependency>

<!-- EasyExcel -->
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>easyexcel</artifactId>
    <version>3.3.3</version>
</dependency>
```

### 2. Configure Profiles

**application-dev.yml** (H2):
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:haobuhao;MODE=MySQL;DB_CLOSE_DELAY=-1
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  sql:
    init:
      mode: always
      schema-locations: classpath:db/schema.sql
      data-locations: classpath:db/data.sql

server:
  port: 8080
```

**application-prod.yml** (TiDB):
```yaml
spring:
  datasource:
    url: jdbc:mysql://${TIDB_HOST:localhost}:${TIDB_PORT:4000}/haobuhao?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: ${TIDB_USER:root}
    password: ${TIDB_PASSWORD:}
```

### 3. Run Backend

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Access: `http://localhost:8080`
H2 Console: `http://localhost:8080/h2-console`

---

## Frontend Quick Start

### 1. Create Vue2 Project

```bash
npx @vue/cli create frontend --preset default
cd frontend
```

### 2. Install Dependencies

```bash
npm install element-ui vuex@3 vue-router@3 axios echarts vue-echarts
```

### 3. Run Frontend

```bash
npm run serve
```

Access: `http://localhost:8081` (auto-proxy to backend :8080)

---

## Key Development Flows

### Score Calculation Flow

```
User saves indicator data
  → POST /api/indicator-data
    → IndicatorDataService.save()
      → ScoreCalculationService.recalculate(periodId)
        1. Query all indicator_data for this period
        2. For each quantitative indicator:
           - Find min/max across all systems
           - Calculate normalized score per system
        3. For each system:
           - Aggregate dimension scores (weighted)
           - Calculate total score (weighted)
        4. Persist all score_result records
      → Return success
```

### Weight Update Flow

```
Admin updates weights
  → PUT /api/weights
    → WeightService.update()
      1. Validate weights sum = 100%
      2. Update weight_config (version++)
      3. Insert weight_change_log entries
      4. Trigger ScoreCalculationService.recalculateAll()
      → Return new version
```
