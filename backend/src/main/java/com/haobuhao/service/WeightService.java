package com.haobuhao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.dto.WeightUpdateRequest;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.entity.WeightChangeLog;
import com.haobuhao.entity.WeightConfig;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import com.haobuhao.mapper.WeightChangeLogMapper;
import com.haobuhao.mapper.WeightConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeightService {

    private final WeightConfigMapper weightConfigMapper;
    private final WeightChangeLogMapper weightChangeLogMapper;
    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final com.haobuhao.mapper.DimensionMapper dimensionMapper;
    private final ScoreCalculationService scoreCalculationService;

    public List<WeightConfig> getWeights() {
        return weightConfigMapper.selectList(
                new LambdaQueryWrapper<WeightConfig>().orderByAsc(WeightConfig::getTargetType, WeightConfig::getTargetId));
    }

    @Transactional
    public void updateWeights(WeightUpdateRequest request, String username) {
        log.info("更新权重配置: 操作人={}, 变更项={}", username, request.getItems().size());

        // 校验维度权重总和
        validateWeightSums(request);

        // 获取当前最新版本号
        int newVersion = getNextVersion();

        for (WeightUpdateRequest.WeightItem item : request.getItems()) {
            WeightConfig config = weightConfigMapper.selectOne(
                    new LambdaQueryWrapper<WeightConfig>()
                            .eq(WeightConfig::getTargetType, item.getTargetType())
                            .eq(WeightConfig::getTargetId, item.getTargetId()));

            if (config == null) {
                throw new IllegalArgumentException("权重配置不存在: " + item.getTargetType() + "/" + item.getTargetId());
            }

            Integer oldWeight = config.getWeight();
            if (oldWeight.equals(item.getWeight())) continue;

            // 更新权重
            config.setWeight(item.getWeight());
            config.setUpdatedAt(LocalDateTime.now());
            weightConfigMapper.updateById(config);

            // 记录变更日志
            WeightChangeLog changeLog = new WeightChangeLog();
            changeLog.setTargetType(item.getTargetType());
            changeLog.setTargetId(item.getTargetId());
            changeLog.setOldWeight(oldWeight);
            changeLog.setNewWeight(item.getWeight());
            changeLog.setVersion(newVersion);
            changeLog.setChangedBy(username);
            changeLog.setChangedAt(LocalDateTime.now());
            weightChangeLogMapper.insert(changeLog);
        }

        // 触发全量重算
        scoreCalculationService.recalculateAll();
    }

    public List<WeightChangeLog> getHistory(String targetType, String targetId) {
        LambdaQueryWrapper<WeightChangeLog> wrapper = new LambdaQueryWrapper<>();
        if (targetType != null && !targetType.isEmpty()) {
            wrapper.eq(WeightChangeLog::getTargetType, targetType);
        }
        if (targetId != null && !targetId.isEmpty()) {
            wrapper.eq(WeightChangeLog::getTargetId, targetId);
        }
        wrapper.orderByDesc(WeightChangeLog::getChangedAt);
        return weightChangeLogMapper.selectList(wrapper);
    }

    private void validateWeightSums(WeightUpdateRequest request) {
        Map<String, List<WeightUpdateRequest.WeightItem>> grouped = request.getItems().stream()
                .collect(Collectors.groupingBy(WeightUpdateRequest.WeightItem::getTargetType));

        // 验证 DIMENSION 权重总和 = 100
        List<WeightUpdateRequest.WeightItem> dimItems = grouped.get("DIMENSION");
        if (dimItems != null) {
            int sum = dimItems.stream()
                    .mapToInt(WeightUpdateRequest.WeightItem::getWeight)
                    .sum();
            if (sum != 100) {
                throw new IllegalArgumentException("维度权重总和必须等于 100%，当前: " + sum + "%");
            }
        }

        // 验证每个维度下的 INDICATOR 权重总和 = 100
        List<WeightUpdateRequest.WeightItem> indItems = grouped.get("INDICATOR");
        if (indItems != null && !indItems.isEmpty()) {
            // 按维度分组校验
            Map<String, List<WeightUpdateRequest.WeightItem>> indByDim = indItems.stream()
                    .collect(Collectors.groupingBy(this::getDimensionNameFromTargetId));
            
            for (Map.Entry<String, List<WeightUpdateRequest.WeightItem>> entry : indByDim.entrySet()) {
                String dimName = entry.getKey();
                List<WeightUpdateRequest.WeightItem> items = entry.getValue();
                int sum = items.stream().mapToInt(WeightUpdateRequest.WeightItem::getWeight).sum();
                if (sum != 100) {
                    throw new IllegalArgumentException("维度 " + dimName + " 下的指标权重总和必须等于 100%，当前: " + sum + "%");
                }
            }
        }
    }

    // 辅助方法：从指标的 targetId 获取其所属维度名称
    private String getDimensionNameFromTargetId(WeightUpdateRequest.WeightItem item) {
        try {
            Long indicatorId = Long.valueOf(item.getTargetId());
            IndicatorDefinition indicator = indicatorDefinitionMapper.selectById(indicatorId);
            if (indicator != null && indicator.getDimensionId() != null) {
                // 查询维度名称
                LambdaQueryWrapper<com.haobuhao.entity.Dimension> dimWrapper = new LambdaQueryWrapper<>();
                dimWrapper.eq(com.haobuhao.entity.Dimension::getId, indicator.getDimensionId());
                com.haobuhao.entity.Dimension dimension = dimensionMapper.selectOne(dimWrapper);
                return dimension != null ? dimension.getName() : "未知维度";
            }
        } catch (NumberFormatException e) {
            log.warn("Invalid indicator ID: {}", item.getTargetId());
        } catch (Exception e) {
            log.warn("Failed to get dimension name for indicator {}: {}", item.getTargetId(), e.getMessage());
        }
        return "未知维度";
    }

    private int getNextVersion() {
        WeightChangeLog latest = weightChangeLogMapper.selectOne(
                new LambdaQueryWrapper<WeightChangeLog>()
                        .orderByDesc(WeightChangeLog::getVersion)
                        .last("LIMIT 1"));
        return latest != null ? latest.getVersion() + 1 : 1;
    }
}