# API Contracts: 001-eval-indicator-system

**Phase**: 1 - Design & Contracts
**Date**: 2026-03-23
**Base URL**: `/api`
**Format**: JSON (application/json)

---

## Common Response Envelope

All API responses use a unified wrapper:

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

Error responses:

```json
{
  "code": 400,
  "message": "权重之和必须等于100%",
  "data": null
}
```

Standard error codes:
- `200`: Success
- `400`: Bad Request (validation error)
- `401`: Unauthorized (not logged in)
- `500`: Internal Server Error

---

## 1. Authentication (FR-012)

### POST /api/auth/login

Login with username and password (config file based). Session managed via HttpSession (JSESSIONID cookie).

**Request**:
```json
{
  "username": "admin",
  "password": "password123"
}
```

**Response (200)**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "username": "admin"
  }
}
```

**Response (401)**:
```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

### POST /api/auth/logout

**Response (200)**:
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

---

## 2. Evaluated Systems (FR-008)

### GET /api/systems

List all evaluated systems.

**Response (200)**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "系统A",
      "description": "核心业务系统",
      "createdAt": "2026-01-15T10:00:00"
    }
  ]
}
```

### POST /api/systems

Create a new system.

**Request**:
```json
{
  "name": "系统B",
  "description": "运营支撑系统"
}
```

**Response (200)**:
```json
{
  "code": 200,
  "data": { "id": 2, "name": "系统B", "description": "运营支撑系统", "createdAt": "2026-03-23T14:00:00" }
}
```

### PUT /api/systems/{id}

Update system info.

**Request**:
```json
{
  "name": "系统B(更新)",
  "description": "运营支撑系统-更新描述"
}
```

---

## 3. Evaluation Periods (FR-008)

### GET /api/periods

List all evaluation periods.

**Response (200)**:
```json
{
  "code": 200,
  "data": [
    { "id": 1, "name": "2026-Q1", "startDate": "2026-01-01", "endDate": "2026-03-31" }
  ]
}
```

### POST /api/periods

Create a new period.

**Request**:
```json
{
  "name": "2026-Q2",
  "startDate": "2026-04-01",
  "endDate": "2026-06-30"
}
```

---

## 4. Indicator Definitions (Read-only)

### GET /api/indicators

List all 31 indicator definitions. Supports dimension filter.

**Query Params**:
- `dimension` (optional): Filter by dimension name (安全/稳定/实用/好用/智能)

**Response (200)**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "智能程度（智能体应用）",
      "dimension": "智能",
      "category": "智能",
      "subCategory": "智能化",
      "formulaDesc": "系统接入智能体的个数",
      "unit": "个数",
      "polarity": "POSITIVE",
      "dataSource": "人工统计，部内评审",
      "sortOrder": 1,
      "qualitativeOptions": null
    },
    {
      "id": 21,
      "name": "信创状态",
      "dimension": "安全",
      "category": "安全",
      "subCategory": "信创",
      "formulaDesc": "已完成/未完成",
      "unit": "定性指标",
      "polarity": "NEUTRAL",
      "dataSource": "人工统计，李奇",
      "sortOrder": 21,
      "qualitativeOptions": ["已完成", "未完成"]
    }
  ]
}
```

---

## 5. Indicator Data Entry (FR-001, FR-002, FR-011)

### GET /api/indicator-data

Get indicator data for a system and period.

**Query Params**:
- `systemId` (required): System ID
- `periodId` (required): Period ID

**Response (200)**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "systemId": 1,
      "periodId": 1,
      "indicatorId": 1,
      "indicatorName": "智能程度（智能体应用）",
      "dimension": "智能",
      "polarity": "POSITIVE",
      "unit": "个数",
      "actualValue": 4.0,
      "qualitativeValue": null
    },
    {
      "id": 21,
      "systemId": 1,
      "periodId": 1,
      "indicatorId": 21,
      "indicatorName": "信创状态",
      "dimension": "安全",
      "polarity": "NEUTRAL",
      "unit": "定性指标",
      "actualValue": null,
      "qualitativeValue": "已完成"
    }
  ]
}
```

### POST /api/indicator-data

Save (batch upsert) indicator data for a system and period.
Triggers score calculation for all systems in this period upon success.

**Request**:
```json
{
  "systemId": 1,
  "periodId": 1,
  "items": [
    { "indicatorId": 1, "actualValue": 4.0, "qualitativeValue": null },
    { "indicatorId": 2, "actualValue": 0.75, "qualitativeValue": null },
    { "indicatorId": 21, "actualValue": null, "qualitativeValue": "已完成" }
  ]
}
```

**Response (200)**:
```json
{
  "code": 200,
  "message": "保存成功，得分已重新计算",
  "data": null
}
```

**Response (400)** - Validation failure:
```json
{
  "code": 400,
  "message": "以下指标缺少必填数据",
  "data": {
    "missingIndicators": [
      { "indicatorId": 5, "indicatorName": "系统访问次数" }
    ]
  }
}
```

---

## 6. Score & Visualization (FR-002, FR-003, FR-004, FR-010)

### GET /api/scores/radar

Get radar chart data for a system and period.

**Query Params**:
- `systemId` (required): System ID
- `periodId` (required): Period ID

**Response (200)**:
```json
{
  "code": 200,
  "data": {
    "systemName": "系统A",
    "periodName": "2026-Q1",
    "totalScore": 82.50,
    "dimensions": [
      { "name": "安全", "score": 85.00, "departmentAvg": 78.50 },
      { "name": "稳定", "score": 90.00, "departmentAvg": 82.00 },
      { "name": "实用", "score": 75.00, "departmentAvg": 70.00 },
      { "name": "好用", "score": 80.00, "departmentAvg": 76.00 },
      { "name": "智能", "score": 82.50, "departmentAvg": 68.00 }
    ],
    "weightVersion": 2
  }
}
```

### GET /api/scores/detail

Get indicator detail table with scores.

**Query Params**:
- `systemId` (required): System ID
- `periodId` (required): Period ID
- `dimension` (optional): Filter by dimension

**Response (200)**:
```json
{
  "code": 200,
  "data": [
    {
      "indicatorId": 1,
      "indicatorName": "智能程度（智能体应用）",
      "dimension": "智能",
      "subCategory": "智能化",
      "unit": "个数",
      "polarity": "POSITIVE",
      "actualValue": 4.0,
      "qualitativeValue": null,
      "score": 100.00,
      "departmentAvgScore": 55.00,
      "weight": 0.2500
    }
  ]
}
```

---

## 7. Score Export (FR-006)

### GET /api/scores/export

Export score detail as Excel file.

**Query Params**:
- `systemId` (required): System ID
- `periodId` (required): Period ID
- `dimension` (optional): Filter by dimension

**Response**: Binary `.xlsx` file download
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- Content-Disposition: `attachment; filename="指标明细_系统A_2026-Q1.xlsx"`

---

## 8. Weight Configuration (FR-007)

### GET /api/weights

Get current weight configuration.

**Response (200)**:
```json
{
  "code": 200,
  "data": {
    "version": 2,
    "dimensions": [
      { "name": "安全", "weight": 0.2000 },
      { "name": "稳定", "weight": 0.2000 },
      { "name": "实用", "weight": 0.2500 },
      { "name": "好用", "weight": 0.2000 },
      { "name": "智能", "weight": 0.1500 }
    ],
    "indicators": {
      "好用": [
        { "indicatorId": 9, "name": "单元测试覆盖度", "weight": 0.0800 },
        { "indicatorId": 10, "name": "代码重复率", "weight": 0.0700 }
      ]
    }
  }
}
```

### PUT /api/weights

Update weight configuration. Triggers score recalculation.

**Request**:
```json
{
  "dimensions": [
    { "name": "安全", "weight": 0.2000 },
    { "name": "稳定", "weight": 0.2000 },
    { "name": "实用", "weight": 0.2500 },
    { "name": "好用", "weight": 0.2000 },
    { "name": "智能", "weight": 0.1500 }
  ],
  "indicators": {
    "好用": [
      { "indicatorId": 9, "weight": 0.0800 },
      { "indicatorId": 10, "weight": 0.0700 }
    ]
  }
}
```

**Response (200)**:
```json
{
  "code": 200,
  "message": "权重更新成功，得分已重新计算",
  "data": { "version": 3 }
}
```

**Response (400)**:
```json
{
  "code": 400,
  "message": "维度权重之和必须等于100%，当前为95%",
  "data": null
}
```

### GET /api/weights/history

Get weight change log.

**Query Params**:
- `targetType` (optional): DIMENSION / INDICATOR
- `targetId` (optional): Specific dimension name or indicator ID

**Response (200)**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "targetType": "DIMENSION",
      "targetId": "安全",
      "oldWeight": 0.2000,
      "newWeight": 0.2500,
      "version": 2,
      "changedBy": "admin",
      "changedAt": "2026-03-20T15:30:00"
    }
  ]
}
```
