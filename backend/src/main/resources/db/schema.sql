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

CREATE TABLE IF NOT EXISTS indicator_definition (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    dimension VARCHAR(20) NOT NULL,
    category VARCHAR(50) NOT NULL,
    sub_category VARCHAR(50),
    formula_desc VARCHAR(500),
    unit VARCHAR(30),
    polarity VARCHAR(10) NOT NULL,
    data_source VARCHAR(200),
    sort_order INT NOT NULL DEFAULT 0,
    qualitative_options VARCHAR(500)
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
    weight DECIMAL(5,4) NOT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_weight_config UNIQUE (target_type, target_id)
);

CREATE TABLE IF NOT EXISTS weight_change_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(20) NOT NULL,
    target_id VARCHAR(50) NOT NULL,
    old_weight DECIMAL(5,4) NOT NULL,
    new_weight DECIMAL(5,4) NOT NULL,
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
    dimension VARCHAR(20),
    score_type VARCHAR(20) NOT NULL,
    score DECIMAL(6,2) NOT NULL,
    weight_version INT,
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_score_result UNIQUE (system_id, period_id, score_type, indicator_id, dimension)
);

CREATE INDEX IF NOT EXISTS idx_score_result_sys_period ON score_result(system_id, period_id);
