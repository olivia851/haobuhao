package com.haobuhao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.common.Result;
import com.haobuhao.dto.IndicatorSaveRequest;
import com.haobuhao.entity.*;
import com.haobuhao.mapper.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/indicators")
@RequiredArgsConstructor
public class IndicatorController {

    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final DimensionMapper dimensionMapper;
    private final SubCategoryMapper subCategoryMapper;
    private final CategoryMapper categoryMapper;
    private final WeightConfigMapper weightConfigMapper;
    private final ScoreResultMapper scoreResultMapper;
    private final IndicatorDataMapper indicatorDataMapper;

    @GetMapping
    public Result<List<IndicatorVO>> list(
            @RequestParam(required = false) Long dimensionId) {
        LambdaQueryWrapper<IndicatorDefinition> wrapper = new LambdaQueryWrapper<>();
        if (dimensionId != null) {
            wrapper.eq(IndicatorDefinition::getDimensionId, dimensionId);
        }
        wrapper.orderByAsc(IndicatorDefinition::getSortOrder);
        List<IndicatorDefinition> defs = indicatorDefinitionMapper.selectList(wrapper);

        // Load lookup maps
        Map<Long, String> dimMap = dimensionMapper.selectList(null).stream()
                .collect(Collectors.toMap(Dimension::getId, Dimension::getName));
        Map<Long, SubCategory> subCatMap = subCategoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(SubCategory::getId, sc -> sc));
        Map<Long, String> catMap = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        List<IndicatorVO> result = defs.stream().map(def -> {
            IndicatorVO vo = new IndicatorVO();
            vo.setId(def.getId());
            vo.setName(def.getName());
            vo.setDimensionId(def.getDimensionId());
            vo.setDimension(dimMap.getOrDefault(def.getDimensionId(), ""));
            vo.setSubCategoryId(def.getSubCategoryId());
            SubCategory sc = def.getSubCategoryId() != null ? subCatMap.get(def.getSubCategoryId()) : null;
            if (sc != null) {
                vo.setSubCategory(sc.getName());
                vo.setCategoryId(sc.getCategoryId());
                vo.setCategory(catMap.getOrDefault(sc.getCategoryId(), ""));
            }
            vo.setFormulaDesc(def.getFormulaDesc());
            vo.setUnit(def.getUnit());
            vo.setPolarity(def.getPolarity());
            vo.setDataSource(def.getDataSource());
            vo.setExtractionMethod(def.getExtractionMethod());
            vo.setSortOrder(def.getSortOrder());
            return vo;
        }).collect(Collectors.toList());

        return Result.ok(result);
    }

    @PostMapping
    public Result<IndicatorDefinition> create(@RequestBody IndicatorSaveRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            return Result.error(400, "指标名称不能为空");
        }
        if (request.getDimensionId() == null) {
            return Result.error(400, "必须选择维度");
        }
        if (request.getPolarity() == null || request.getPolarity().isBlank()) {
            return Result.error(400, "必须选择指标性质");
        }

        IndicatorDefinition def = new IndicatorDefinition();
        def.setName(request.getName());
        def.setDimensionId(request.getDimensionId());
        def.setSubCategoryId(request.getSubCategoryId());
        def.setFormulaDesc(request.getFormulaDesc());
        def.setUnit(request.getUnit());
        def.setPolarity(request.getPolarity());
        def.setDataSource(request.getDataSource());
        def.setExtractionMethod(request.getExtractionMethod() != null ? request.getExtractionMethod() : "人工");
        def.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        indicatorDefinitionMapper.insert(def);

        // 同步创建指标权重配置，默认权重0
        WeightConfig wc = new WeightConfig();
        wc.setTargetType("INDICATOR");
        wc.setTargetId(String.valueOf(def.getId()));
        wc.setWeight(0);
        wc.setUpdatedAt(LocalDateTime.now());
        weightConfigMapper.insert(wc);

        return Result.ok(def);
    }

    @PutMapping("/{id}")
    public Result<IndicatorDefinition> update(@PathVariable Long id, @RequestBody IndicatorSaveRequest request) {
        IndicatorDefinition existing = indicatorDefinitionMapper.selectById(id);
        if (existing == null) return Result.error(400, "指标不存在");

        if (request.getName() != null) existing.setName(request.getName());
        if (request.getDimensionId() != null) existing.setDimensionId(request.getDimensionId());
        if (request.getSubCategoryId() != null) existing.setSubCategoryId(request.getSubCategoryId());
        if (request.getFormulaDesc() != null) existing.setFormulaDesc(request.getFormulaDesc());
        if (request.getUnit() != null) existing.setUnit(request.getUnit());
        if (request.getPolarity() != null) existing.setPolarity(request.getPolarity());
        if (request.getDataSource() != null) existing.setDataSource(request.getDataSource());
        if (request.getExtractionMethod() != null) existing.setExtractionMethod(request.getExtractionMethod());
        if (request.getSortOrder() != null) existing.setSortOrder(request.getSortOrder());
        indicatorDefinitionMapper.updateById(existing);
        return Result.ok(existing);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        // 删除关联的数据
        indicatorDataMapper.delete(
                new LambdaQueryWrapper<IndicatorData>().eq(IndicatorData::getIndicatorId, id));
        scoreResultMapper.delete(
                new LambdaQueryWrapper<ScoreResult>().eq(ScoreResult::getIndicatorId, id));
        weightConfigMapper.delete(
                new LambdaQueryWrapper<WeightConfig>()
                        .eq(WeightConfig::getTargetType, "INDICATOR")
                        .eq(WeightConfig::getTargetId, String.valueOf(id)));
        indicatorDefinitionMapper.deleteById(id);
        return Result.ok();
    }

    @Data
    public static class IndicatorVO {
        private Long id;
        private String name;
        private Long dimensionId;
        private String dimension;
        private Long categoryId;
        private String category;
        private Long subCategoryId;
        private String subCategory;
        private String formulaDesc;
        private String unit;
        private String polarity;
        private String dataSource;
        private String extractionMethod;
        private Integer sortOrder;
    }
}
