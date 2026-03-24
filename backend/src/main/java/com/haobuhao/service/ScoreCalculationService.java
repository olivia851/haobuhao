package com.haobuhao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.entity.*;
import com.haobuhao.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreCalculationService {

    private final IndicatorDataMapper indicatorDataMapper;
    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final WeightConfigMapper weightConfigMapper;
    private final ScoreResultMapper scoreResultMapper;
    private final WeightChangeLogMapper weightChangeLogMapper;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Transactional
    public void recalculate(Long periodId) {
        log.info("开始计算得分: periodId={}", periodId);

        // 1. 加载指标定义
        Map<Long, IndicatorDefinition> defMap = indicatorDefinitionMapper.selectList(null)
                .stream().collect(Collectors.toMap(IndicatorDefinition::getId, d -> d));

        // 2. 加载权重配置（百分比整数）
        List<WeightConfig> weights = weightConfigMapper.selectList(null);
        Map<String, Integer> dimWeightMap = new HashMap<>();   // dimensionId -> weight%
        Map<String, Integer> indWeightMap = new HashMap<>();   // indicatorId -> weight%
        for (WeightConfig w : weights) {
            if ("DIMENSION".equals(w.getTargetType())) {
                dimWeightMap.put(w.getTargetId(), w.getWeight());
            } else {
                indWeightMap.put(w.getTargetId(), w.getWeight());
            }
        }

        // 3. 查询该期次 Min-Max
        List<Map<String, Object>> minMaxList = indicatorDataMapper.selectMinMaxByPeriod(periodId);
        Map<Long, BigDecimal> minMap = new HashMap<>();
        Map<Long, BigDecimal> maxMap = new HashMap<>();
        for (Map<String, Object> row : minMaxList) {
            Long indId = ((Number) row.get("indicatorId")).longValue();
            BigDecimal minVal = row.get("minVal") != null ? new BigDecimal(row.get("minVal").toString()) : BigDecimal.ZERO;
            BigDecimal maxVal = row.get("maxVal") != null ? new BigDecimal(row.get("maxVal").toString()) : BigDecimal.ZERO;
            minMap.put(indId, minVal);
            maxMap.put(indId, maxVal);
        }

        // 4. 查询该期次所有 indicator_data
        List<IndicatorData> allData = indicatorDataMapper.selectList(
                new LambdaQueryWrapper<IndicatorData>().eq(IndicatorData::getPeriodId, periodId));

        // 按系统分组
        Map<Long, List<IndicatorData>> bySystem = allData.stream()
                .collect(Collectors.groupingBy(IndicatorData::getSystemId));

        // 获取当前权重版本号
        Integer weightVersion = getLatestWeightVersion();

        // 5. 删除该期次旧得分
        scoreResultMapper.delete(
                new LambdaQueryWrapper<ScoreResult>().eq(ScoreResult::getPeriodId, periodId));

        // 6. 逐系统计算
        List<ScoreResult> results = new ArrayList<>();
        for (Map.Entry<Long, List<IndicatorData>> entry : bySystem.entrySet()) {
            Long systemId = entry.getKey();
            List<IndicatorData> systemData = entry.getValue();

            // 指标级得分 - 按维度分组
            Map<Long, List<BigDecimal>> dimScores = new HashMap<>(); // dimensionId -> [weighted scores]
            Map<Long, Integer> dimWeightSum = new HashMap<>();       // dimensionId -> sum of indicator weights

            for (IndicatorData data : systemData) {
                IndicatorDefinition def = defMap.get(data.getIndicatorId());
                if (def == null) continue;
                if (data.getActualValue() == null) continue;

                BigDecimal min = minMap.getOrDefault(data.getIndicatorId(), BigDecimal.ZERO);
                BigDecimal max = maxMap.getOrDefault(data.getIndicatorId(), BigDecimal.ZERO);
                BigDecimal score;

                BigDecimal range = max.subtract(min);
                if (range.compareTo(BigDecimal.ZERO) == 0) {
                    score = HUNDRED;
                } else if ("POSITIVE".equals(def.getPolarity())) {
                    score = data.getActualValue().subtract(min)
                            .divide(range, 4, RoundingMode.HALF_UP)
                            .multiply(HUNDRED);
                } else {
                    // NEGATIVE
                    score = max.subtract(data.getActualValue())
                            .divide(range, 4, RoundingMode.HALF_UP)
                            .multiply(HUNDRED);
                }

                // 限制在 0-100
                score = score.max(BigDecimal.ZERO).min(HUNDRED).setScale(2, RoundingMode.HALF_UP);

                // 保存指标级得分
                ScoreResult indResult = new ScoreResult();
                indResult.setSystemId(systemId);
                indResult.setPeriodId(periodId);
                indResult.setIndicatorId(data.getIndicatorId());
                indResult.setScoreType("INDICATOR");
                indResult.setScore(score);
                indResult.setWeightVersion(weightVersion);
                indResult.setCalculatedAt(LocalDateTime.now());
                results.add(indResult);

                // 累加维度得分
                Long dimId = def.getDimensionId();
                int indWeight = indWeightMap.getOrDefault(String.valueOf(def.getId()), 0);
                BigDecimal weightedScore = score.multiply(new BigDecimal(indWeight));
                dimScores.computeIfAbsent(dimId, k -> new ArrayList<>()).add(weightedScore);
                dimWeightSum.merge(dimId, indWeight, Integer::sum);
            }

            // 维度级得分
            BigDecimal totalScore = BigDecimal.ZERO;
            int totalDimWeight = 0;

            for (Long dimId : dimScores.keySet()) {
                List<BigDecimal> weighted = dimScores.get(dimId);
                int wSum = dimWeightSum.getOrDefault(dimId, 0);
                BigDecimal dimScore;
                if (wSum == 0) {
                    dimScore = BigDecimal.ZERO;
                } else {
                    dimScore = weighted.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(new BigDecimal(wSum), 4, RoundingMode.HALF_UP);
                }
                dimScore = dimScore.setScale(2, RoundingMode.HALF_UP);

                ScoreResult dimResult = new ScoreResult();
                dimResult.setSystemId(systemId);
                dimResult.setPeriodId(periodId);
                dimResult.setDimensionId(dimId);
                dimResult.setScoreType("DIMENSION");
                dimResult.setScore(dimScore);
                dimResult.setWeightVersion(weightVersion);
                dimResult.setCalculatedAt(LocalDateTime.now());
                results.add(dimResult);

                int dw = dimWeightMap.getOrDefault(String.valueOf(dimId), 0);
                totalScore = totalScore.add(dimScore.multiply(new BigDecimal(dw)));
                totalDimWeight += dw;
            }

            // 总分
            BigDecimal finalTotal;
            if (totalDimWeight == 0) {
                finalTotal = BigDecimal.ZERO;
            } else {
                finalTotal = totalScore.divide(new BigDecimal(totalDimWeight), 2, RoundingMode.HALF_UP);
            }

            ScoreResult totalResult = new ScoreResult();
            totalResult.setSystemId(systemId);
            totalResult.setPeriodId(periodId);
            totalResult.setScoreType("TOTAL");
            totalResult.setScore(finalTotal);
            totalResult.setWeightVersion(weightVersion);
            totalResult.setCalculatedAt(LocalDateTime.now());
            results.add(totalResult);
        }

        // 7. 批量插入
        for (ScoreResult r : results) {
            scoreResultMapper.insert(r);
        }

        log.info("得分计算完成: periodId={}, 生成 {} 条得分记录", periodId, results.size());
    }

    public void recalculateAll() {
        log.info("开始全量重算得分");
        List<Long> periodIds = indicatorDataMapper.selectDistinctPeriodIds();
        for (Long periodId : periodIds) {
            recalculate(periodId);
        }
    }

    private Integer getLatestWeightVersion() {
        WeightChangeLog latest = weightChangeLogMapper.selectOne(
                new LambdaQueryWrapper<WeightChangeLog>()
                        .orderByDesc(WeightChangeLog::getVersion)
                        .last("LIMIT 1"));
        return latest != null ? latest.getVersion() : 1;
    }
}
