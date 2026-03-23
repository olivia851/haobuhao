package com.haobuhao.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.haobuhao.dto.IndicatorDataSaveRequest;
import com.haobuhao.dto.IndicatorImportDTO;
import com.haobuhao.dto.IndicatorTemplateDTO;
import com.haobuhao.entity.IndicatorDefinition;
import com.haobuhao.mapper.IndicatorDefinitionMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndicatorDataImportService {

    private final IndicatorDefinitionMapper indicatorDefinitionMapper;
    private final IndicatorDataService indicatorDataService;

    static String polarityToChinese(String polarity) {
        if (polarity == null) return "";
        return switch (polarity) {
            case "POSITIVE" -> "正向指标↑";
            case "NEGATIVE" -> "负向指标↓";
            case "NEUTRAL" -> "/";
            default -> polarity;
        };
    }

    /**
     * 下载导入模板 (包含指标定义信息，用户只需填写"实际值"或"定性值"列)
     */
    public void downloadTemplate(HttpServletResponse response) {
        try {
            String fileName = URLEncoder.encode("指标数据导入模板", StandardCharsets.UTF_8) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

            List<IndicatorDefinition> defs = indicatorDefinitionMapper.selectList(null);
            List<IndicatorTemplateDTO> templateData = defs.stream().map(def -> {
                IndicatorTemplateDTO dto = new IndicatorTemplateDTO();
                dto.setIndicatorId(def.getId());
                dto.setIndicatorName(def.getName());
                dto.setDimension(def.getDimension());
                dto.setUnit(def.getUnit());
                dto.setPolarity(polarityToChinese(def.getPolarity()));
                dto.setQualitativeOptions(def.getQualitativeOptions());
                return dto;
            }).collect(Collectors.toList());

            EasyExcel.write(response.getOutputStream(), IndicatorTemplateDTO.class)
                    .sheet("指标数据")
                    .doWrite(templateData);
        } catch (Exception e) {
            log.error("下载导入模板失败", e);
            throw new RuntimeException("下载模板失败");
        }
    }

    /**
     * 导入 Excel 数据
     */
    public int importData(Long systemId, Long periodId, MultipartFile file) {
        Map<Long, IndicatorDefinition> defMap = indicatorDefinitionMapper.selectList(null)
                .stream().collect(Collectors.toMap(IndicatorDefinition::getId, d -> d));

        List<IndicatorImportDTO> importRows = new ArrayList<>();
        try {
            EasyExcel.read(file.getInputStream(), IndicatorImportDTO.class, new ReadListener<IndicatorImportDTO>() {
                @Override
                public void invoke(IndicatorImportDTO data, AnalysisContext context) {
                    importRows.add(data);
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    log.info("Excel 解析完成，共 {} 行", importRows.size());
                }
            }).sheet().doRead();
        } catch (Exception e) {
            log.error("读取 Excel 失败", e);
            throw new IllegalArgumentException("Excel 文件格式错误，请使用模板文件");
        }

        // 转换为 SaveRequest 并走已有的保存逻辑
        List<IndicatorDataSaveRequest.Item> items = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < importRows.size(); i++) {
            IndicatorImportDTO row = importRows.get(i);
            int rowNum = i + 2; // Excel 行号 (1是表头)

            if (row.getIndicatorId() == null) {
                errors.add("第" + rowNum + "行: 指标ID为空");
                continue;
            }
            if (!defMap.containsKey(row.getIndicatorId())) {
                errors.add("第" + rowNum + "行: 指标ID " + row.getIndicatorId() + " 不存在");
                continue;
            }

            // 只处理有值的行
            if (row.getActualValue() == null && (row.getQualitativeValue() == null || row.getQualitativeValue().isEmpty())) {
                continue;
            }

            IndicatorDataSaveRequest.Item item = new IndicatorDataSaveRequest.Item();
            item.setIndicatorId(row.getIndicatorId());
            item.setActualValue(row.getActualValue());
            item.setQualitativeValue(row.getQualitativeValue());
            items.add(item);
        }

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("导入数据校验失败: " + String.join("; ", errors));
        }

        if (items.isEmpty()) {
            throw new IllegalArgumentException("没有有效的数据可导入，请检查 Excel 中是否填写了实际值或定性值");
        }

        IndicatorDataSaveRequest request = new IndicatorDataSaveRequest();
        request.setSystemId(systemId);
        request.setPeriodId(periodId);
        request.setItems(items);

        indicatorDataService.save(request);

        log.info("成功导入 {} 条指标数据 (systemId={}, periodId={})", items.size(), systemId, periodId);
        return items.size();
    }

    /**
     * 导出当前指标数据为 Excel
     */
    public void exportData(Long systemId, Long periodId, HttpServletResponse response) {
        try {
            List<IndicatorDefinition> defs = indicatorDefinitionMapper.selectList(null);
            Map<Long, IndicatorDefinition> defMap = defs.stream()
                    .collect(Collectors.toMap(IndicatorDefinition::getId, d -> d));

            var dataList = indicatorDataService.getBySystemAndPeriod(systemId, periodId);
            Map<Long, com.haobuhao.entity.IndicatorData> dataMap = dataList.stream()
                    .collect(Collectors.toMap(com.haobuhao.entity.IndicatorData::getIndicatorId, d -> d, (a, b) -> a));

            List<IndicatorTemplateDTO> exportData = defs.stream().map(def -> {
                IndicatorTemplateDTO dto = new IndicatorTemplateDTO();
                dto.setIndicatorId(def.getId());
                dto.setIndicatorName(def.getName());
                dto.setDimension(def.getDimension());
                dto.setUnit(def.getUnit());
                dto.setPolarity(polarityToChinese(def.getPolarity()));
                dto.setQualitativeOptions(def.getQualitativeOptions());

                var data = dataMap.get(def.getId());
                if (data != null) {
                    dto.setActualValue(data.getActualValue());
                    dto.setQualitativeValue(data.getQualitativeValue());
                }
                return dto;
            }).collect(Collectors.toList());

            String fileName = URLEncoder.encode("指标数据", StandardCharsets.UTF_8) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

            EasyExcel.write(response.getOutputStream(), IndicatorTemplateDTO.class)
                    .sheet("指标数据")
                    .doWrite(exportData);
        } catch (Exception e) {
            log.error("导出指标数据失败", e);
            throw new RuntimeException("导出失败");
        }
    }
}
