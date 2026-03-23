package com.haobuhao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.haobuhao.common.Result;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/indicators")
@RequiredArgsConstructor
public class IndicatorController {

    private final IndicatorDefinitionMapper indicatorDefinitionMapper;

    @GetMapping
    public Result<List<IndicatorDefinition>> list(
            @RequestParam(required = false) String dimension) {
        LambdaQueryWrapper<IndicatorDefinition> wrapper = new LambdaQueryWrapper<>();
        if (dimension != null && !dimension.isEmpty()) {
            wrapper.eq(IndicatorDefinition::getDimension, dimension);
        }
        wrapper.orderByAsc(IndicatorDefinition::getSortOrder);
        return Result.ok(indicatorDefinitionMapper.selectList(wrapper));
    }
}
