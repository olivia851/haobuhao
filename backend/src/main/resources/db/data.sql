-- 好不好评价指标体系 - 初始化数据
-- 31 条指标定义 + 36 条默认权重配置

-- ========== 指标定义 (indicator_definition) ==========

-- 智能 (4条)
INSERT INTO indicator_definition (name, dimension, category, sub_category, formula_desc, unit, polarity, data_source, sort_order, qualitative_options) VALUES
('智能程度（智能体应用）', '智能', '智能', '智能化', '系统接入智能体的个数', '个数', 'POSITIVE', '人工统计，部内评审', 1, NULL),
('智能覆盖度（有没有）', '智能', '智能', '智能化', '有智能功能的一级菜单的数量 / 一级菜单数量', '百分比', 'POSITIVE', '人工统计，部内评审', 2, NULL),
('智能使用率（推广程度）', '智能', '智能', '智能化', '用户使用智能功能次数（每个统计周期）', '次数', 'POSITIVE', '系统提取，脚本自动收集分析', 3, NULL),
('智能接受度（好不好）', '智能', '智能', '智能化', '用户点赞数 / 用户点赞+点踩数（每个统计周期）', '百分比', 'POSITIVE', '系统提取，脚本自动收集分析', 4, NULL);

-- 实用 (3条)
INSERT INTO indicator_definition (name, dimension, category, sub_category, formula_desc, unit, polarity, data_source, sort_order, qualitative_options) VALUES
('系统访问次数', '实用', '业务支撑', '业务支撑', '标准值1，根据量级对应系数（一个统计周期）', '系数', 'POSITIVE', '系统提取，脚本自动收集分析', 5, NULL),
('各系统业务指标（业务量、运维量）', '实用', '业务支撑', '业务支撑', '衡量系统运行负载程度（各系统业务指标清单）', '流程数量等', 'NEUTRAL', '人工统计，产品经理', 6, '["高","中","低"]'),
('获奖情况', '实用', '外部认可', '获奖情况', '获奖时间、名称、级别（公司、集团、行业、国家）', '个数/级别', 'POSITIVE', '人工统计', 8, NULL);

-- 好用 (12条)
INSERT INTO indicator_definition (name, dimension, category, sub_category, formula_desc, unit, polarity, data_source, sort_order, qualitative_options) VALUES
('单元测试覆盖度', '好用', '交付质量', '代码质量', '流水线跑出的覆盖率', '百分比', 'POSITIVE', '系统提取', 9, NULL),
('代码重复率', '好用', '交付质量', '代码质量', '流水线跑出的重复率', '百分比', 'NEGATIVE', '系统提取', 10, NULL),
('生产缺陷数', '好用', '交付质量', '系统质量', '内部台账-系统监控报警-确认是缺陷的个数', '个数', 'NEGATIVE', '人工统计，服务部', 11, NULL),
('平均响应时间', '好用', '体验流畅', '及时性', 'Σ（事件开始办理-事件达到二线）的时间/所有转到二线的事件总数', '小时', 'NEGATIVE', '系统提取，服务部', 12, NULL),
('最长响应时间', '好用', '体验流畅', '及时性', 'max{（事件开始办理-事件达到二线）的时间}', '小时', 'NEGATIVE', '系统提取，服务部', 13, NULL),
('按时解决率', '好用', '体验流畅', '及时性', '在希望解决的时间内完成的数量/总数', '百分比', 'POSITIVE', '系统提取，服务部', 14, NULL),
('平均事件数（率）', '好用', '体验流畅', '易用性', '一线事件数/用户访问次数', '百分比', 'NEGATIVE', '复合方式，服务部、部内统计工具', 15, NULL),
('待优化功能点数', '好用', '体验流畅', '易用性', '服务部提供的优化点个数', '个数', 'NEGATIVE', '人工统计，服务部', 16, NULL),
('好用标准覆盖率', '好用', '体验流畅', '易用性', '=项目标准条目数/业务二部系统"好用"标准', '百分比', 'POSITIVE', '人工统计，部内评审', 17, NULL),
('好用标准达成率', '好用', '体验流畅', '易用性', '="好用"达标条目数/项目标准条目数', '百分比', 'POSITIVE', '人工统计，部内评审', 18, NULL),
('需求交付平均时间', '好用', '响应迅速', '需求交付效率', '=Σ(待发布时间-需求登记时间)/需求个数', '人日', 'NEGATIVE', '复合方式，运营系统导出', 19, NULL),
('需求等待开发平均时间（负载程度）', '好用', '响应迅速', '需求交付效率', '=Σ(启动开发时间-需求提交开发时间)/需求个数', '人日', 'NEUTRAL', '复合方式，运营系统导出', 20, '["高","中","低"]');

-- 安全 (6条)
INSERT INTO indicator_definition (name, dimension, category, sub_category, formula_desc, unit, polarity, data_source, sort_order, qualitative_options) VALUES
('信创状态', '安全', '安全', '信创', '已完成/未完成', '定性指标', 'NEUTRAL', '人工统计', 21, '["已完成","未完成"]'),
('等保级别', '安全', '安全', '等保级别', '评测通过/不通过', '级别', 'NEUTRAL', '人工统计', 22, '["评测通过","不通过"]'),
('待修补的安全漏洞数', '安全', '安全', '安全漏洞', '截至某个统计周期，待修补的漏洞数量', '个数', 'NEGATIVE', '系统提取，漏洞线上管理导出', 23, NULL),
('漏洞平均修复时间', '安全', '安全', '安全漏洞', 'Σ漏洞修复的时间/漏洞总数量', '小时', 'NEGATIVE', '系统提取，漏洞线上管理导出', 24, NULL),
('接口鉴权覆盖率', '安全', '安全', '接口鉴权', '接口开了访问控制的/接口总个数', '百分比', 'POSITIVE', '人工统计，需求、技术协同检查', 25, NULL),
('每月安全事件次数', '安全', '安全', '安全事件', '公司认定为准', '次数', 'NEGATIVE', '人工统计，综合部', 26, NULL);

-- 稳定 (5条)
INSERT INTO indicator_definition (name, dimension, category, sub_category, formula_desc, unit, polarity, data_source, sort_order, qualitative_options) VALUES
('可用性', '稳定', '稳定', '稳定性', '正常运行时间 / (正常 + 故障时间) > 99.9%', '百分比', 'POSITIVE', '人工统计，综合部', 27, NULL),
('事故数及严重度', '稳定', '稳定', '稳定性', 'sum(严重度 * 事故数量)', '分数', 'NEGATIVE', '人工统计，综合部', 28, NULL),
('违规操作事件数', '稳定', '合规', '合规性', '违规操作事件数', '个数', 'NEGATIVE', '人工统计，综合部', 29, NULL),
('审计问题数', '稳定', '合规', '合规性', '审计问题数', '个数', 'NEGATIVE', '人工统计，综合部', 30, NULL),
('审计问题整改完成率', '稳定', '合规', '合规性', '已完成/审计问题总数', '百分比', 'POSITIVE', '人工统计，综合部', 31, NULL);

-- ========== 权重配置 (weight_config) ==========

-- 5 个维度等权重
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('DIMENSION', '安全', 0.2000),
('DIMENSION', '稳定', 0.2000),
('DIMENSION', '实用', 0.2000),
('DIMENSION', '好用', 0.2000),
('DIMENSION', '智能', 0.2000);

-- 智能维度: 4 个指标，各 0.2500
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '1', 0.2500),
('INDICATOR', '2', 0.2500),
('INDICATOR', '3', 0.2500),
('INDICATOR', '4', 0.2500);

-- 实用维度: 3 个指标
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '5', 0.3334),
('INDICATOR', '6', 0.3333),
('INDICATOR', '7', 0.3333);

-- 好用维度: 12 个指标
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '8', 0.0837),
('INDICATOR', '9', 0.0833),
('INDICATOR', '10', 0.0833),
('INDICATOR', '11', 0.0833),
('INDICATOR', '12', 0.0833),
('INDICATOR', '13', 0.0833),
('INDICATOR', '14', 0.0833),
('INDICATOR', '15', 0.0833),
('INDICATOR', '16', 0.0833),
('INDICATOR', '17', 0.0833),
('INDICATOR', '18', 0.0833),
('INDICATOR', '19', 0.0831);

-- 安全维度: 6 个指标
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '20', 0.1667),
('INDICATOR', '21', 0.1667),
('INDICATOR', '22', 0.1667),
('INDICATOR', '23', 0.1667),
('INDICATOR', '24', 0.1666),
('INDICATOR', '25', 0.1666);

-- 稳定维度: 5 个指标，各 0.2000
INSERT INTO weight_config (target_type, target_id, weight) VALUES
('INDICATOR', '26', 0.2000),
('INDICATOR', '27', 0.2000),
('INDICATOR', '28', 0.2000),
('INDICATOR', '29', 0.2000),
('INDICATOR', '30', 0.2000);
