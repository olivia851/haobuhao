package com.haobuhao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.common.Result;
import com.haobuhao.entity.Dimension;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.entity.WeightConfig;
import com.haobuhao.mapper.DimensionMapper;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import com.haobuhao.mapper.WeightConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dimensions")
@RequiredArgsConstructor
public class DimensionController {

    private final DimensionMapper dimensionMapper;
    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final WeightConfigMapper weightConfigMapper;

    @GetMapping
    public Result<List<Dimension>> list() {
        return Result.ok(dimensionMapper.selectList(
                new LambdaQueryWrapper<Dimension>().orderByAsc(Dimension::getSortOrder)));
    }

    @PostMapping
    public Result<Dimension> create(@RequestBody Dimension dimension) {
        if (dimension.getName() == null || dimension.getName().isBlank()) {
            return Result.error(400, "维度名称不能为空");
        }
        Long existing = dimensionMapper.selectCount(
                new LambdaQueryWrapper<Dimension>().eq(Dimension::getName, dimension.getName()));
        if (existing > 0) {
            return Result.error(400, "维度名称已存在");
        }
        dimension.setCreatedAt(LocalDateTime.now());
        dimension.setUpdatedAt(LocalDateTime.now());
        if (dimension.getSortOrder() == null) dimension.setSortOrder(0);
        dimensionMapper.insert(dimension);

        // 同步创建维度权重配置，默认权重0
        WeightConfig wc = new WeightConfig();
        wc.setTargetType("DIMENSION");
        wc.setTargetId(String.valueOf(dimension.getId()));
        wc.setWeight(0);
        wc.setUpdatedAt(LocalDateTime.now());
        weightConfigMapper.insert(wc);

        return Result.ok(dimension);
    }

    @PutMapping("/{id}")
    public Result<Dimension> update(@PathVariable Long id, @RequestBody Dimension dimension) {
        Dimension existing = dimensionMapper.selectById(id);
        if (existing == null) {
            return Result.error(400, "维度不存在");
        }
        if (dimension.getName() != null && !dimension.getName().isBlank()) {
            Long dup = dimensionMapper.selectCount(
                    new LambdaQueryWrapper<Dimension>()
                            .eq(Dimension::getName, dimension.getName())
                            .ne(Dimension::getId, id));
            if (dup > 0) {
                return Result.error(400, "维度名称已存在");
            }
            existing.setName(dimension.getName());
        }
        if (dimension.getSortOrder() != null) existing.setSortOrder(dimension.getSortOrder());
        existing.setUpdatedAt(LocalDateTime.now());
        dimensionMapper.updateById(existing);
        return Result.ok(existing);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        Long indicatorCount = indicatorDefinitionMapper.selectCount(
                new LambdaQueryWrapper<IndicatorDefinition>().eq(IndicatorDefinition::getDimensionId, id));
        if (indicatorCount > 0) {
            return Result.error(400, "该维度下还有 " + indicatorCount + " 个指标，无法删除");
        }
        dimensionMapper.deleteById(id);
        // 同步删除维度权重配置
        weightConfigMapper.delete(
                new LambdaQueryWrapper<WeightConfig>()
                        .eq(WeightConfig::getTargetType, "DIMENSION")
                        .eq(WeightConfig::getTargetId, String.valueOf(id)));
        return Result.ok();
    }
}
