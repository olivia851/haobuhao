-- 好不好评价指标体系 - 数据库建表脚本
-- 兼容 H2 (MySQL mode) 和 TiDB (MySQL compatible)

CREATE TABLE IF NOT EXISTS evaluated_system (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_system_name UNIQUE (name)
);

CREATE TABLE IF NOT EXISTS evaluation_period (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_period_name UNIQUE (name)
);

-- 维度表（独立管理）
CREATE TABLE IF NOT EXISTS dimension (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_dimension_name UNIQUE (name)
);

-- 类别表
CREATE TABLE IF NOT EXISTS category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_category_name UNIQUE (name)
);

-- 小类表（属于类别）
CREATE TABLE IF NOT EXISTS sub_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    category_id BIGINT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sub_cat_name_cat UNIQUE (name, category_id)
);

CREATE TABLE IF NOT EXISTS indicator_definition (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    dimension_id BIGINT NOT NULL,
    sub_category_id BIGINT,
    formula_desc VARCHAR(500),
    unit VARCHAR(30),
    polarity VARCHAR(10) NOT NULL,
    data_source VARCHAR(200),
    extraction_method VARCHAR(10) NOT NULL DEFAULT '人工',
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS indicator_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    system_id BIGINT NOT NULL,
    period_id BIGINT NOT NULL,
    indicator_id BIGINT NOT NULL,
    actual_value DECIMAL(10,4),
    qualitative_value VARCHAR(100),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_indicator_data UNIQUE (system_id, period_id, indicator_id)
);

CREATE INDEX IF NOT EXISTS idx_indicator_data_sys_period ON indicator_data(system_id, period_id);
CREATE INDEX IF NOT EXISTS idx_indicator_data_ind_period ON indicator_data(indicator_id, period_id);

CREATE TABLE IF NOT EXISTS weight_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(20) NOT NULL,
    target_id VARCHAR(50) NOT NULL,
    weight INT NOT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_weight_config UNIQUE (target_type, target_id)
);

CREATE TABLE IF NOT EXISTS weight_change_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(20) NOT NULL,
    target_id VARCHAR(50) NOT NULL,
    old_weight INT NOT NULL,
    new_weight INT NOT NULL,
    version INT NOT NULL,
    changed_by VARCHAR(50) NOT NULL,
    changed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_weight_log_target ON weight_change_log(target_type, target_id);

CREATE TABLE IF NOT EXISTS score_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    system_id BIGINT NOT NULL,
    period_id BIGINT NOT NULL,
    indicator_id BIGINT,
    dimension_id BIGINT,
    score_type VARCHAR(20) NOT NULL,
    score DECIMAL(6,2) NOT NULL,
    weight_version INT,
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_score_result UNIQUE (system_id, period_id, score_type, indicator_id, dimension_id)
);

CREATE INDEX IF NOT EXISTS idx_score_result_sys_period ON score_result(system_id, period_id);
