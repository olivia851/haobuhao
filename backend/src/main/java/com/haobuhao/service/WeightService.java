package com.haobuhao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.dto.WeightUpdateRequest;
import com.haobuhao.entity.WeightChangeLog;
import com.haobuhao.entity.WeightConfig;
import com.haobuhao.mapper.WeightChangeLogMapper;
import com.haobuhao.mapper.WeightConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final ScoreCalculationService scoreCalculationService;

    public List<WeightConfig> getWeights() {
        return weightConfigMapper.selectList(
                new LambdaQueryWrapper<WeightConfig>().orderByAsc(WeightConfig::getTargetType, WeightConfig::getTargetId));
    }

    @Transactional
    public void updateWeights(WeightUpdateRequest request, String username) {
        log.info("更新权重配置: 操作人={}, 变更项={}", username, request.getItems().size());

        // 校验维度权重总和和指标权重总和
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

            BigDecimal oldWeight = config.getWeight();
            if (oldWeight.compareTo(item.getWeight()) == 0) continue;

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

        // 验证 DIMENSION 权重总和 = 1.0
        List<WeightUpdateRequest.WeightItem> dimItems = grouped.get("DIMENSION");
        if (dimItems != null) {
            BigDecimal sum = dimItems.stream()
                    .map(WeightUpdateRequest.WeightItem::getWeight)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (sum.compareTo(BigDecimal.ONE) != 0) {
                throw new IllegalArgumentException("维度权重总和必须等于 1.0，当前: " + sum);
            }
        }
    }

    private int getNextVersion() {
        WeightChangeLog latest = weightChangeLogMapper.selectOne(
                new LambdaQueryWrapper<WeightChangeLog>()
                        .orderByDesc(WeightChangeLog::getVersion)
                        .last("LIMIT 1"));
        return latest != null ? latest.getVersion() + 1 : 1;
    }
}
