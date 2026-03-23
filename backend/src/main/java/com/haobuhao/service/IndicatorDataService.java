package com.haobuhao.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.dto.IndicatorDataSaveRequest;
import com.haobuhao.entity.IndicatorData;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.mapper.IndicatorDataMapper;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndicatorDataService {

    private final IndicatorDataMapper indicatorDataMapper;
    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final ScoreCalculationService scoreCalculationService;

    @Transactional
    public void save(IndicatorDataSaveRequest request) {
        log.info("保存指标数据: systemId={}, periodId={}, items={}", 
                request.getSystemId(), request.getPeriodId(), 
                request.getItems() != null ? request.getItems().size() : 0);

        if (request.getSystemId() == null || request.getPeriodId() == null) {
            throw new IllegalArgumentException("systemId 和 periodId 不能为空");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("指标数据不能为空");
        }

        // 加载指标定义用于校验
        Map<Long, IndicatorDefinition> defMap = indicatorDefinitionMapper.selectList(null)
                .stream().collect(Collectors.toMap(IndicatorDefinition::getId, d -> d));

        // 校验必填字段
        List<String> errors = new ArrayList<>();
        for (IndicatorDataSaveRequest.Item item : request.getItems()) {
            IndicatorDefinition def = defMap.get(item.getIndicatorId());
            if (def == null) {
                errors.add("指标ID " + item.getIndicatorId() + " 不存在");
                continue;
            }
            if ("NEUTRAL".equals(def.getPolarity())) {
                if (item.getQualitativeValue() == null || item.getQualitativeValue().isEmpty()) {
                    errors.add("定性指标「" + def.getName() + "」缺少 qualitativeValue");
                }
            } else {
                if (item.getActualValue() == null) {
                    errors.add("定量指标「" + def.getName() + "」缺少 actualValue");
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("校验失败: " + String.join("; ", errors));
        }

        // 批量 upsert
        for (IndicatorDataSaveRequest.Item item : request.getItems()) {
            LambdaQueryWrapper<IndicatorData> wrapper = new LambdaQueryWrapper<IndicatorData>()
                    .eq(IndicatorData::getSystemId, request.getSystemId())
                    .eq(IndicatorData::getPeriodId, request.getPeriodId())
                    .eq(IndicatorData::getIndicatorId, item.getIndicatorId());

            IndicatorData existing = indicatorDataMapper.selectOne(wrapper);
            if (existing != null) {
                existing.setActualValue(item.getActualValue());
                existing.setQualitativeValue(item.getQualitativeValue());
                existing.setUpdatedAt(LocalDateTime.now());
                indicatorDataMapper.updateById(existing);
            } else {
                IndicatorData data = new IndicatorData();
                data.setSystemId(request.getSystemId());
                data.setPeriodId(request.getPeriodId());
                data.setIndicatorId(item.getIndicatorId());
                data.setActualValue(item.getActualValue());
                data.setQualitativeValue(item.getQualitativeValue());
                data.setCreatedAt(LocalDateTime.now());
                data.setUpdatedAt(LocalDateTime.now());
                indicatorDataMapper.insert(data);
            }
        }

        // 保存成功后触发该期次得分重算
        scoreCalculationService.recalculate(request.getPeriodId());
    }

    public List<IndicatorData> getBySystemAndPeriod(Long systemId, Long periodId) {
        return indicatorDataMapper.selectList(
                new LambdaQueryWrapper<IndicatorData>()
                        .eq(IndicatorData::getSystemId, systemId)
                        .eq(IndicatorData::getPeriodId, periodId));
    }
}
