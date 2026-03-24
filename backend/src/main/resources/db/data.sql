-- 好不好评价指标体系 - 初始化数据
-- 维度、类别、小类、指标定义、权重配置、系统、期次

-- ========== 系统 (evaluated_system) ==========
INSERT INTO evaluated_system (id, name, description) VALUES
(1, '核心业务系统', '企业核心业务支撑平台'),
(2, '数据分析平台', '大数据分析与可视化系统'),
(3, '客户管理系统', 'CRM客户关系管理平台');

-- ========== 期次 (evaluation_period) ==========
INSERT INTO evaluation_period (id, name, start_date, end_date) VALUES
(1, '2024年第一季度', '2024-01-01', '2024-03-31'),
(2, '2024年第二季度', '2024-04-01', '2024-06-30'),
(3, '2024年第三季度', '2024-07-01', '2024-09-30');

-- ========== 维度 (dimension) ==========
INSERT INTO dimension (id, name, sort_order) VALUES
(1, '安全', 1),
(2, '稳定', 2),
(3, '实用', 3),
(4, '好用', 4),
(5, '智能', 5);

-- ========== 类别 (category) ==========
INSERT INTO category (id, name, sort_order) VALUES
(1, '智能', 1),
(2, '业务支撑', 2),
(3, '外部认可', 3),
(4, '交付质量', 4),
(5, '体验流畅', 5),
(6, '响应迅速', 6),
(7, '安全', 7),
(8, '稳定', 8),
(9, '合规', 9);

-- ========== 小类 (sub_category) ==========
INSERT INTO sub_category (id, name, category_id, sort_order) VALUES
(1, '智能化', 1, 1),
(2, '业务支撑', 2, 1),
(3, '获奖情况', 3, 1),
(4, '代码质量', 4, 1),
(5, '系统质量', 4, 2),
(6, '及时性', 5, 1),
(7, '易用性', 5, 2),
(8, '需求交付效率', 6, 1),

(10, '等保级别', 7, 2),
(11, '安全漏洞', 7, 3),
(12, '接口鉴权', 7, 4),
(13, '安全事件', 7, 5),
(14, '稳定性', 8, 1),
(15, '合规性', 9, 1);

-- ========== 指标定义 (indicator_definition) ==========

-- 智能维度 (dimension_id=5, 4条)
INSERT INTO indicator_definition (id, name, dimension_id, sub_category_id, formula_desc, unit, polarity, data_source, extraction_method, sort_order) VALUES
(1, '智能程度（智能体应用）', 5, 1, '系统接入智能体的个数', '个', 'POSITIVE', '人工统计，部内评审', '人工', 1),
(2, '智能覆盖度（有没有）', 5, 1, '有智能功能的一级菜单的数量 / 一级菜单数量', '%', 'POSITIVE', '人工统计，部内评审', '人工', 2),
(3, '智能使用率（推广程度）', 5, 1, '用户使用智能功能次数（每个统计周期）', '次', 'POSITIVE', '系统提取，脚本自动收集分析', '自动', 3),
(4, '智能接受度（好不好）', 5, 1, '用户点赞数 / 用户点赞+点踩数（每个统计周期）', '%', 'POSITIVE', '系统提取，脚本自动收集分析', '自动', 4);

-- 实用维度 (dimension_id=3, 3条)
INSERT INTO indicator_definition (id, name, dimension_id, sub_category_id, formula_desc, unit, polarity, data_source, extraction_method, sort_order) VALUES
(5, '系统访问次数', 3, 2, '标准值1，根据量级对应系数（一个统计周期）', '次', 'POSITIVE', '系统提取，脚本自动收集分析', '自动', 5),
(6, '各系统业务指标（业务量、运维量）', 3, 2, '衡量系统运行负载程度（各系统业务指标清单）', '个', 'POSITIVE', '人工统计，产品经理', '人工', 6),
(7, '获奖情况', 3, 3, '获奖时间、名称、级别（公司、集团、行业、国家）', '个', 'POSITIVE', '人工统计', '人工', 8);

-- 好用维度 (dimension_id=4, 12条)
INSERT INTO indicator_definition (id, name, dimension_id, sub_category_id, formula_desc, unit, polarity, data_source, extraction_method, sort_order) VALUES
(8, '单元测试覆盖度', 4, 4, '流水线跑出的覆盖率', '%', 'POSITIVE', '系统提取', '自动', 9),
(9, '代码重复率', 4, 4, '流水线跑出的重复率', '%', 'NEGATIVE', '系统提取', '自动', 10),
(10, '生产缺陷数', 4, 5, '内部台账-系统监控报警-确认是缺陷的个数', '个', 'NEGATIVE', '人工统计，服务部', '人工', 11),
(11, '平均响应时间', 4, 6, 'Σ（事件开始办理-事件达到二线）的时间/所有转到二线的事件总数', '小时', 'NEGATIVE', '系统提取，服务部', '自动', 12),
(12, '最长响应时间', 4, 6, 'max{（事件开始办理-事件达到二线）的时间}', '小时', 'NEGATIVE', '系统提取，服务部', '自动', 13),
(13, '按时解决率', 4, 6, '在希望解决的时间内完成的数量/总数', '%', 'POSITIVE', '系统提取，服务部', '自动', 14),
(14, '平均事件数（率）', 4, 7, '一线事件数/用户访问次数', '%', 'NEGATIVE', '复合方式，服务部、部内统计工具', '人工', 15),
(15, '待优化功能点数', 4, 7, '服务部提供的优化点个数', '个', 'NEGATIVE', '人工统计，服务部', '人工', 16),
(16, '好用标准覆盖率', 4, 7, '=项目标准条目数/业务二部系统"好用"标准', '%', 'POSITIVE', '人工统计，部内评审', '人工', 17),
(17, '好用标准达成率', 4, 7, '="好用"达标条目数/项目标准条目数', '%', 'POSITIVE', '人工统计，部内评审', '人工', 18),
(18, '需求交付平均时间', 4, 8, '=Σ(待发布时间-需求登记时间)/需求个数', '人日', 'NEGATIVE', '复合方式，运营系统导出', '人工', 19),
(19, '需求等待开发平均时间（负载程度）', 4, 8, '=Σ(启动开发时间-需求提交开发时间)/需求个数', '人日', 'POSITIVE', '复合方式，运营系统导出', '人工', 20);

-- 安全维度 (dimension_id=1, 6条)
INSERT INTO indicator_definition (id, name, dimension_id, sub_category_id, formula_desc, unit, polarity, data_source, extraction_method, sort_order) VALUES
(22, '待修补的安全漏洞数', 1, 11, '截至某个统计周期，待修补的漏洞数量', '个', 'NEGATIVE', '系统提取，漏洞线上管理导出', '自动', 23),
(23, '漏洞平均修复时间', 1, 11, 'Σ漏洞修复的时间/漏洞总数量', '小时', 'NEGATIVE', '系统提取，漏洞线上管理导出', '自动', 24),
(24, '接口鉴权覆盖率', 1, 12, '接口开了访问控制的/接口总个数', '%', 'POSITIVE', '人工统计，需求、技术协同检查', '人工', 25),
(25, '每月安全事件次数', 1, 13, '公司认定为准', '次数', 'NEGATIVE', '人工统计，综合部', '人工', 26);

-- 稳定维度 (dimension_id=2, 5条)
INSERT INTO indicator_definition (id, name, dimension_id, sub_category_id, formula_desc, unit, polarity, data_source, extraction_method, sort_order) VALUES
(26, '可用性', 2, 14, '正常运行时间 / (正常 + 故障时间) > 99.9%', '%', 'POSITIVE', '人工统计，综合部', '人工', 27),
(27, '事故数及严重度', 2, 14, 'sum(严重度 * 事故数量)', '个', 'NEGATIVE', '人工统计，综合部', '人工', 28),
(28, '违规操作事件数', 2, 15, '违规操作事件数', '个', 'NEGATIVE', '人工统计，综合部', '人工', 29),
(29, '审计问题数', 2, 15, '审计问题数', '个', 'NEGATIVE', '人工统计，综合部', '人工', 30),
(30, '审计问题整改完成率', 2, 15, '已完成/审计问题总数', '%', 'POSITIVE', '人工统计，综合部', '人工', 31);

-- ========== 权重配置 (weight_config) ==========

-- 5 个维度权重（百分比整数，合计100）
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('DIMENSION', '1', 20),
('DIMENSION', '2', 20),
('DIMENSION', '3', 20),
('DIMENSION', '4', 20),
('DIMENSION', '5', 20);

-- 智能维度: 4 个指标，各 25%
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '1', 25),
('INDICATOR', '2', 25),
('INDICATOR', '3', 25),
('INDICATOR', '4', 25);

-- 实用维度: 3 个指标
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '5', 34),
('INDICATOR', '6', 33),
('INDICATOR', '7', 33);

-- 好用维度: 12 个指标
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '8', 9),
('INDICATOR', '9', 8),
('INDICATOR', '10', 8),
('INDICATOR', '11', 8),
('INDICATOR', '12', 8),
('INDICATOR', '13', 9),
('INDICATOR', '14', 8),
('INDICATOR', '15', 8),
('INDICATOR', '16', 9),
('INDICATOR', '17', 9),
('INDICATOR', '18', 8),
('INDICATOR', '19', 8);

-- 安全维度: 6 个指标
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '20', 17),
('INDICATOR', '21', 17),
('INDICATOR', '22', 17),
('INDICATOR', '23', 17),
('INDICATOR', '24', 16),
('INDICATOR', '25', 16);

-- 稳定维度: 5 个指标，各 20%
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '26', 20),
('INDICATOR', '27', 20),
('INDICATOR', '28', 20),
('INDICATOR', '29', 20),
('INDICATOR', '30', 20);
