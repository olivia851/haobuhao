package com.haobuhao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.common.Result;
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
    private final ScoreExportService scoreExportService;

    private static final String[] DIMENSIONS = {"安全", "稳定", "实用", "好用", "智能"};

    @GetMapping("/radar")
    public Result<RadarChartResponse> radar(
            @RequestParam Long systemId,
            @RequestParam Long periodId) {

        EvaluatedSystem system = systemMapper.selectById(systemId);
        EvaluationPeriod period = periodMapper.selectById(periodId);
        if (system == null || period == null) {
            return Result.error(400, "系统或期次不存在");
        }

        List<ScoreResult> systemScores = scoreResultMapper.selectList(
                new LambdaQueryWrapper<ScoreResult>()
                        .eq(ScoreResult::getSystemId, systemId)
                        .eq(ScoreResult::getPeriodId, periodId));

        Map<String, BigDecimal> dimScoreMap = systemScores.stream()
                .filter(s -> "DIMENSION".equals(s.getScoreType()))
                .collect(Collectors.toMap(ScoreResult::getDimension, ScoreResult::getScore, (a, b) -> a));

        BigDecimal totalScore = systemScores.stream()
                .filter(s -> "TOTAL".equals(s.getScoreType()))
                .map(ScoreResult::getScore)
                .findFirst().orElse(BigDecimal.ZERO);

        List<ScoreResult> allDimScores = scoreResultMapper.selectList(
                new LambdaQueryWrapper<ScoreResult>()
                        .eq(ScoreResult::getPeriodId, periodId)
                        .eq(ScoreResult::getScoreType, "DIMENSION"));

        Map<String, List<BigDecimal>> dimAllScores = allDimScores.stream()
                .collect(Collectors.groupingBy(ScoreResult::getDimension,
                        Collectors.mapping(ScoreResult::getScore, Collectors.toList())));

        RadarChartResponse resp = new RadarChartResponse();
        resp.setSystemName(system.getName());
        resp.setPeriodName(period.getName());
        resp.setTotalScore(totalScore);

        List<RadarChartResponse.DimensionScore> dims = new ArrayList<>();
        for (String dim : DIMENSIONS) {
            RadarChartResponse.DimensionScore ds = new RadarChartResponse.DimensionScore();
            ds.setName(dim);
            ds.setScore(dimScoreMap.getOrDefault(dim, BigDecimal.ZERO));

            List<BigDecimal> allScoresForDim = dimAllScores.getOrDefault(dim, List.of());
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
            @RequestParam(required = false) String dimension) {

        List<IndicatorDefinition> defs = indicatorDefMapper.selectList(
                new LambdaQueryWrapper<IndicatorDefinition>()
                        .eq(dimension != null && !dimension.isEmpty(), IndicatorDefinition::getDimension, dimension)
                        .orderByAsc(IndicatorDefinition::getSortOrder));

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

        // 部门平均 (该期次所有系统该指标的平均得分)
        List<ScoreResult> allIndScores = scoreResultMapper.selectList(
                new LambdaQueryWrapper<ScoreResult>()
                        .eq(ScoreResult::getPeriodId, periodId)
                        .eq(ScoreResult::getScoreType, "INDICATOR"));
        Map<Long, List<BigDecimal>> avgMap = allIndScores.stream()
                .collect(Collectors.groupingBy(ScoreResult::getIndicatorId,
                        Collectors.mapping(ScoreResult::getScore, Collectors.toList())));

        Map<String, BigDecimal> weightMap = weightConfigMapper.selectList(null).stream()
                .filter(w -> "INDICATOR".equals(w.getTargetType()))
                .collect(Collectors.toMap(WeightConfig::getTargetId, WeightConfig::getWeight, (a, b) -> a));

        List<ScoreDetailResponse> result = new ArrayList<>();
        for (IndicatorDefinition def : defs) {
            ScoreDetailResponse row = new ScoreDetailResponse();
            row.setIndicatorName(def.getName());
            row.setDimension(def.getDimension());
            row.setSubCategory(def.getSubCategory());
            row.setUnit(def.getUnit());
            row.setPolarity(def.getPolarity());

            IndicatorData data = dataMap.get(def.getId());
            if (data != null) {
                row.setActualValue(data.getActualValue());
                row.setQualitativeValue(data.getQualitativeValue());
            }

            row.setScore(scoreMap.getOrDefault(def.getId(), null));

            List<BigDecimal> allForInd = avgMap.getOrDefault(def.getId(), List.of());
            if (!allForInd.isEmpty()) {
                row.setDepartmentAvgScore(allForInd.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(new BigDecimal(allForInd.size()), 2, RoundingMode.HALF_UP));
            }

            row.setWeight(weightMap.getOrDefault(String.valueOf(def.getId()), null));
            result.add(row);
        }
        return Result.ok(result);
    }

    @GetMapping("/export")
    public void export(
            @RequestParam Long systemId,
            @RequestParam Long periodId,
            @RequestParam(required = false) String dimension,
            HttpServletResponse response) {
        Result<List<ScoreDetailResponse>> detailResult = detail(systemId, periodId, dimension);
        scoreExportService.export(detailResult.getData(), response);
    }
}
