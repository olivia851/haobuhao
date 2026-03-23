package com.haobuhao.controller;

import com.haobuhao.common.Result;
import com.haobuhao.dto.IndicatorDataResponse;
import com.haobuhao.dto.IndicatorDataSaveRequest;
import com.haobuhao.entity.IndicatorData;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import com.haobuhao.service.IndicatorDataImportService;
import com.haobuhao.service.IndicatorDataService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/indicator-data")
@RequiredArgsConstructor
public class IndicatorDataController {

    private final IndicatorDataService indicatorDataService;
    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final IndicatorDataImportService indicatorDataImportService;

    @GetMapping
    public Result<List<IndicatorDataResponse>> get(
            @RequestParam Long systemId,
            @RequestParam Long periodId) {
        List<IndicatorData> dataList = indicatorDataService.getBySystemAndPeriod(systemId, periodId);
        Map<Long, IndicatorDefinition> defMap = indicatorDefinitionMapper.selectList(null)
                .stream().collect(Collectors.toMap(IndicatorDefinition::getId, d -> d));

        List<IndicatorDataResponse> result = new ArrayList<>();
        for (IndicatorData data : dataList) {
            IndicatorDataResponse resp = new IndicatorDataResponse();
            resp.setId(data.getId());
            resp.setIndicatorId(data.getIndicatorId());
            resp.setActualValue(data.getActualValue());
            resp.setQualitativeValue(data.getQualitativeValue());

            IndicatorDefinition def = defMap.get(data.getIndicatorId());
            if (def != null) {
                resp.setIndicatorName(def.getName());
                resp.setDimension(def.getDimension());
                resp.setPolarity(def.getPolarity());
                resp.setUnit(def.getUnit());
                resp.setQualitativeOptions(def.getQualitativeOptions());
            }
            result.add(resp);
        }
        return Result.ok(result);
    }

    @PostMapping
    public Result<?> save(@RequestBody IndicatorDataSaveRequest request) {
        indicatorDataService.save(request);
        return Result.ok();
    }

    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) {
        indicatorDataImportService.downloadTemplate(response);
    }

    @PostMapping("/import")
    public Result<?> importData(
            @RequestParam Long systemId,
            @RequestParam Long periodId,
            @RequestParam("file") MultipartFile file) {
        int count = indicatorDataImportService.importData(systemId, periodId, file);
        return Result.ok("成功导入 " + count + " 条指标数据");
    }

    @GetMapping("/export")
    public void exportData(
            @RequestParam Long systemId,
            @RequestParam Long periodId,
            HttpServletResponse response) {
        indicatorDataImportService.exportData(systemId, periodId, response);
    }
}
