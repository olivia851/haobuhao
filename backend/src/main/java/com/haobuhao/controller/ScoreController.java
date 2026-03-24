package com.haobuhao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.common.Result;
import com.haobuhao.dto.ComparisonResponse;
import com.haobuhao.dto.RadarChartResponse;
import com.haobuhao.dto.ScoreDetailResponse;
import com.haobuhao.entity.*;
import com.haobuhao.mapper.*;
import com.haobuhao.service.ScoreExportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreResultMapper scoreResultMapper;
    private final EvaluatedSystemMapper systemMapper;
    private final EvaluationPeriodMapper periodMapper;
    private final IndicatorDefinitionMapper indicatorDefMapper;
    private final IndicatorDataMapper indicatorDataMapper;
    private final WeightConfigMapper weightConfigMapper;
    private final DimensionMapper dimensionMapper;
    private final SubCategoryMapper subCategoryMapper;
    private final CategoryMapper categoryMapper;
    private final ScoreExportService scoreExportService;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @GetMapping("/radar")
    public Result<RadarChartResponse> radar(
            @RequestParam Long systemId,
            @RequestParam Long periodId) {

        EvaluatedSystem system = systemMapper.selectById(systemId);
        EvaluationPeriod period = periodMapper.selectById(periodId);
        if (system == null || period == null) {
            return Result.error(400, "系统或期次不存在");
        }

        // 加载维度
        List<Dimension> dimensions = dimensionMapper.selectList(
                new LambdaQueryWrapper<Dimension>().orderByAsc(Dimension::getSortOrder));

        List<ScoreResult> systemScores = scoreResultMapper.selectList(
                new LambdaQueryWrapper<ScoreResult>()
                        .eq(ScoreResult::getSystemId, systemId)
                        .eq(ScoreResult::getPeriodId, periodId));

        Map<Long, BigDecimal> dimScoreMap = systemScores.stream()
                .filter(s -> "DIMENSION".equals(s.getScoreType()))
                .collect(Collectors.toMap(ScoreResult::getDimensionId, ScoreResult::getScore, (a, b) -> a));

        BigDecimal totalScore = systemScores.stream()
                .filter(s -> "TOTAL".equals(s.getScoreType()))
                .map(ScoreResult::getScore)
                .findFirst().orElse(BigDecimal.ZERO);

        // 部门平均：该期次所有系统的维度得分平均值
        List<ScoreResult> allDimScores = scoreResultMapper.selectList(
                new LambdaQueryWrapper<ScoreResult>()
                        .eq(ScoreResult::getPeriodId, periodId)
                        .eq(ScoreResult::getScoreType, "DIMENSION"));

        Map<Long, List<BigDecimal>> dimAllScores = allDimScores.stream()
                .filter(s -> s.getDimensionId() != null)
                .collect(Collectors.groupingBy(ScoreResult::getDimensionId,
                        Collectors.mapping(ScoreResult::getScore, Collectors.toList())));

        RadarChartResponse resp = new RadarChartResponse();
        resp.setSystemName(system.getName());
        resp.setPeriodName(period.getName());
        resp.setTotalScore(totalScore);

        List<RadarChartResponse.DimensionScore> dims = new ArrayList<>();
        for (Dimension dim : dimensions) {
            RadarChartResponse.DimensionScore ds = new RadarChartResponse.DimensionScore();
            ds.setName(dim.getName());
            ds.setScore(dimScoreMap.getOrDefault(dim.getId(), BigDecimal.ZERO));

            List<BigDecimal> allScoresForDim = dimAllScores.getOrDefault(dim.getId(), List.of());
            if (!allScoresForDim.isEmpty()) {
                BigDecimal avg = allScoresForDim.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(new BigDecimal(allScoresForDim.size()), 2, RoundingMode.HALF_UP);
                ds.setDepartmentAvg(avg);
            } else {
                ds.setDepartmentAvg(BigDecimal.ZERO);
            }
            dims.add(ds);
        }
        resp.setDimensions(dims);
        return Result.ok(resp);
    }

    @GetMapping("/detail")
    public Result<List<ScoreDetailResponse>> detail(
            @RequestParam Long systemId,
            @RequestParam Long periodId,
            @RequestParam(required = false) Long dimensionId) {

        LambdaQueryWrapper<IndicatorDefinition> defWrapper = new LambdaQueryWrapper<>();
        if (dimensionId != null) {
            defWrapper.eq(IndicatorDefinition::getDimensionId, dimensionId);
        }
        defWrapper.orderByAsc(IndicatorDefinition::getSortOrder);
        List<IndicatorDefinition> defs = indicatorDefMapper.selectList(defWrapper);

        // Lookup maps
        Map<Long, String> dimMap = dimensionMapper.selectList(null).stream()
                .collect(Collectors.toMap(Dimension::getId, Dimension::getName));
        Map<Long, SubCategory> subCatMap = subCategoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(SubCategory::getId, sc -> sc));
        Map<Long, String> catMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        Map<Long, IndicatorData> dataMap = indicatorDataMapper.selectList(
                new LambdaQueryWrapper<IndicatorData>()
                        .eq(IndicatorData::getSystemId, systemId)
                        .eq(IndicatorData::getPeriodId, periodId))
                .stream().collect(Collectors.toMap(IndicatorData::getIndicatorId, d -> d, (a, b) -> a));

        Map<Long, BigDecimal> scoreMap = scoreResultMapper.selectList(
                new LambdaQueryWrapper<ScoreResult>()
                        .eq(ScoreResult::getSystemId, systemId)
                        .eq(ScoreResult::getPeriodId, periodId)
                        .eq(ScoreResult::getScoreType, "INDICATOR"))
                .stream().collect(Collectors.toMap(ScoreResult::getIndicatorId, ScoreResult::getScore, (a, b) -> a));

        Map<String, Integer> weightMap = weightConfigMapper.selectList(null).stream()
                .filter(w -> "INDICATOR".equals(w.getTargetType()))
                .collect(Collectors.toMap(WeightConfig::getTargetId, WeightConfig::getWeight, (a, b) -> a));

        List<ScoreDetailResponse> result = new ArrayList<>();
        for (IndicatorDefinition def : defs) {
            ScoreDetailResponse row = new ScoreDetailResponse();
            row.setIndicatorName(def.getName());
            row.setDimension(dimMap.getOrDefault(def.getDimensionId(), ""));
            SubCategory sc = def.getSubCategoryId() != null ? subCatMap.get(def.getSubCategoryId()) : null;
            if (sc != null) {
                row.setCategory(catMap.getOrDefault(sc.getCategoryId(), ""));
                row.setSubCategory(sc.getName());
            }
            row.setUnit(def.getUnit());
            row.setPolarity(def.getPolarity());

            IndicatorData data = dataMap.get(def.getId());
            if (data != null) {
                row.setActualValue(data.getActualValue());
            }

            row.setScore(scoreMap.getOrDefault(def.getId(), null));
            row.setWeight(weightMap.getOrDefault(String.valueOf(def.getId()), null));
            result.add(row);
        }
        return Result.ok(result);
    }

    @GetMapping("/export")
    public void export(
            @RequestParam Long systemId,
            @RequestParam Long periodId,
            @RequestParam(required = false) Long dimensionId,
            HttpServletResponse response) {
        Result<List<ScoreDetailResponse>> detailResult = detail(systemId, periodId, dimensionId);
        scoreExportService.export(detailResult.getData(), response);
    }

    @GetMapping("/comparison")
    public Result<ComparisonResponse> comparison(
            @RequestParam Long periodId,
            @RequestParam List<Long> systemIds) {

        if (systemIds == null || systemIds.size() < 2) {
            return Result.error(400, "至少选择 2 个系统进行对比");
        }

        EvaluationPeriod period = periodMapper.selectById(periodId);
        if (period == null) return Result.error(400, "期次不存在");

        // 加载系统信息
        List<EvaluatedSystem> systems = systemMapper.selectBatchIds(systemIds);
        Map<Long, String> sysNameMap = systems.stream()
                .collect(Collectors.toMap(EvaluatedSystem::getId, EvaluatedSystem::getName));

        // 加载维度
        List<Dimension> dimensions = dimensionMapper.selectList(
                new LambdaQueryWrapper<Dimension>().orderByAsc(Dimension::getSortOrder));

        // 加载指标定义
        List<IndicatorDefinition> defs = indicatorDefMapper.selectList(
                new LambdaQueryWrapper<IndicatorDefinition>().orderByAsc(IndicatorDefinition::getSortOrder));
        Map<Long, IndicatorDefinition> defMap = defs.stream()
                .collect(Collectors.toMap(IndicatorDefinition::getId, d -> d));

        // 加载权重
        Map<String, Integer> dimWeightMap = new HashMap<>();
        Map<String, Integer> indWeightMap = new HashMap<>();
        for (WeightConfig w : weightConfigMapper.selectList(null)) {
            if ("DIMENSION".equals(w.getTargetType())) {
                dimWeightMap.put(w.getTargetId(), w.getWeight());
            } else {
                indWeightMap.put(w.getTargetId(), w.getWeight());
            }
        }

        // 加载选定系统的指标数据
        List<IndicatorData> allData = indicatorDataMapper.selectList(
                new LambdaQueryWrapper<IndicatorData>()
                        .eq(IndicatorData::getPeriodId, periodId)
                        .in(IndicatorData::getSystemId, systemIds));

        // 按指标分组，计算 min/max
        Map<Long, Map<Long, BigDecimal>> dataByIndicator = new HashMap<>(); // indicatorId -> (systemId -> value)
        for (IndicatorData data : allData) {
            if (data.getActualValue() != null) {
                dataByIndicator.computeIfAbsent(data.getIndicatorId(), k -> new HashMap<>())
                        .put(data.getSystemId(), data.getActualValue());
            }
        }

        Map<Long, BigDecimal> minMap = new HashMap<>();
        Map<Long, BigDecimal> maxMap = new HashMap<>();
        for (Map.Entry<Long, Map<Long, BigDecimal>> entry : dataByIndicator.entrySet()) {
            Collection<BigDecimal> values = entry.getValue().values();
            minMap.put(entry.getKey(), values.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
            maxMap.put(entry.getKey(), values.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        }

        // 计算每个系统每个指标的归一化得分
        // indicatorId -> (systemId -> score)
        Map<Long, Map<Long, BigDecimal>> scoresByIndicator = new HashMap<>();
        for (Map.Entry<Long, Map<Long, BigDecimal>> entry : dataByIndicator.entrySet()) {
            Long indId = entry.getKey();
            IndicatorDefinition def = defMap.get(indId);
            if (def == null) continue;

            BigDecimal min = minMap.get(indId);
            BigDecimal max = maxMap.get(indId);
            BigDecimal range = max.subtract(min);

            Map<Long, BigDecimal> sysScores = new HashMap<>();
            for (Map.Entry<Long, BigDecimal> sysEntry : entry.getValue().entrySet()) {
                BigDecimal score;
                if (range.compareTo(BigDecimal.ZERO) == 0) {
                    score = HUNDRED;
                } else if ("POSITIVE".equals(def.getPolarity())) {
                    score = sysEntry.getValue().subtract(min)
                            .divide(range, 4, RoundingMode.HALF_UP)
                            .multiply(HUNDRED);
                } else {
                    score = max.subtract(sysEntry.getValue())
                            .divide(range, 4, RoundingMode.HALF_UP)
                            .multiply(HUNDRED);
                }
                score = score.max(BigDecimal.ZERO).min(HUNDRED).setScale(2, RoundingMode.HALF_UP);
                sysScores.put(sysEntry.getKey(), score);
            }
            scoresByIndicator.put(indId, sysScores);
        }

        // 构建响应：按维度分组
        Map<Long, List<IndicatorDefinition>> defsByDim = defs.stream()
                .collect(Collectors.groupingBy(IndicatorDefinition::getDimensionId));

        // 计算每个系统的维度得分和总分
        // systemId -> dimensionId -> dimScore
        Map<Long, Map<Long, BigDecimal>> sysDimScores = new HashMap<>();
        Map<Long, BigDecimal> sysTotalScores = new HashMap<>();

        for (Long sysId : systemIds) {
            Map<Long, BigDecimal> dimScoresForSys = new HashMap<>();
            BigDecimal totalWeightedScore = BigDecimal.ZERO;
            int totalDimWeight = 0;

            for (Dimension dim : dimensions) {
                List<IndicatorDefinition> dimDefs = defsByDim.getOrDefault(dim.getId(), List.of());
                BigDecimal weightedSum = BigDecimal.ZERO;
                int weightSum = 0;

                for (IndicatorDefinition def : dimDefs) {
                    Map<Long, BigDecimal> indScores = scoresByIndicator.get(def.getId());
                    if (indScores == null) continue;
                    BigDecimal score = indScores.get(sysId);
                    if (score == null) continue;

                    int indWeight = indWeightMap.getOrDefault(String.valueOf(def.getId()), 0);
                    weightedSum = weightedSum.add(score.multiply(new BigDecimal(indWeight)));
                    weightSum += indWeight;
                }

                BigDecimal dimScore;
                if (weightSum == 0) {
                    dimScore = BigDecimal.ZERO;
                } else {
                    dimScore = weightedSum.divide(new BigDecimal(weightSum), 2, RoundingMode.HALF_UP);
                }
                dimScoresForSys.put(dim.getId(), dimScore);

                int dw = dimWeightMap.getOrDefault(String.valueOf(dim.getId()), 0);
                totalWeightedScore = totalWeightedScore.add(dimScore.multiply(new BigDecimal(dw)));
                totalDimWeight += dw;
            }

            sysDimScores.put(sysId, dimScoresForSys);
            BigDecimal total = totalDimWeight == 0 ? BigDecimal.ZERO
                    : totalWeightedScore.divide(new BigDecimal(totalDimWeight), 2, RoundingMode.HALF_UP);
            sysTotalScores.put(sysId, total);
        }

        // 构建响应
        ComparisonResponse resp = new ComparisonResponse();
        resp.setPeriodName(period.getName());

        List<ComparisonResponse.SystemSummary> sysSummaries = new ArrayList<>();
        for (Long sysId : systemIds) {
            ComparisonResponse.SystemSummary ss = new ComparisonResponse.SystemSummary();
            ss.setSystemId(sysId);
            ss.setSystemName(sysNameMap.getOrDefault(sysId, ""));
            ss.setTotalScore(sysTotalScores.getOrDefault(sysId, BigDecimal.ZERO));
            sysSummaries.add(ss);
        }
        resp.setSystems(sysSummaries);

        List<ComparisonResponse.DimensionGroup> dimGroups = new ArrayList<>();
        for (Dimension dim : dimensions) {
            ComparisonResponse.DimensionGroup dg = new ComparisonResponse.DimensionGroup();
            dg.setDimensionId(dim.getId());
            dg.setDimensionName(dim.getName());

            Map<Long, BigDecimal> dimScoresMap = new HashMap<>();
            for (Long sysId : systemIds) {
                dimScoresMap.put(sysId, sysDimScores.getOrDefault(sysId, Map.of()).getOrDefault(dim.getId(), BigDecimal.ZERO));
            }
            dg.setDimensionScores(dimScoresMap);

            List<ComparisonResponse.IndicatorRow> rows = new ArrayList<>();
            for (IndicatorDefinition def : defsByDim.getOrDefault(dim.getId(), List.of())) {
                ComparisonResponse.IndicatorRow row = new ComparisonResponse.IndicatorRow();
                row.setIndicatorId(def.getId());
                row.setIndicatorName(def.getName());
                row.setUnit(def.getUnit());
                row.setPolarity(def.getPolarity());
                row.setWeight(indWeightMap.getOrDefault(String.valueOf(def.getId()), 0));

                Map<Long, BigDecimal> actualVals = new HashMap<>();
                Map<Long, BigDecimal> scores = new HashMap<>();
                Map<Long, BigDecimal> indData = dataByIndicator.getOrDefault(def.getId(), Map.of());
                Map<Long, BigDecimal> indScores = scoresByIndicator.getOrDefault(def.getId(), Map.of());
                for (Long sysId : systemIds) {
                    actualVals.put(sysId, indData.get(sysId));
                    scores.put(sysId, indScores.get(sysId));
                }
                row.setActualValues(actualVals);
                row.setScores(scores);
                rows.add(row);
            }
            dg.setIndicators(rows);
            dimGroups.add(dg);
        }
        resp.setDimensions(dimGroups);

        return Result.ok(resp);
    }
}
