package com.haobuhao.service;

import com.alibaba.excel.EasyExcel;
import com.haobuhao.dto.IndicatorExportDTO;
import com.haobuhao.dto.ScoreDetailResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ScoreExportService {

    public void export(List<ScoreDetailResponse> details, HttpServletResponse response) {
        try {
            String fileName = URLEncoder.encode("指标明细数据", StandardCharsets.UTF_8) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

            List<IndicatorExportDTO> data = details.stream().map(d -> {
                IndicatorExportDTO dto = new IndicatorExportDTO();
                dto.setIndicatorName(d.getIndicatorName());
                dto.setDimension(d.getDimension());
                dto.setSubCategory(d.getSubCategory());
                dto.setUnit(d.getUnit());
                dto.setPolarity(IndicatorDataImportService.polarityToChinese(d.getPolarity()));
                dto.setActualValue(d.getActualValue());
                dto.setQualitativeValue(d.getQualitativeValue());
                dto.setScore(d.getScore());
                dto.setDepartmentAvgScore(d.getDepartmentAvgScore());
                dto.setWeight(d.getWeight());
                return dto;
            }).collect(Collectors.toList());

            EasyExcel.write(response.getOutputStream(), IndicatorExportDTO.class)
                    .sheet("指标明细")
                    .doWrite(data);
        } catch (Exception e) {
            log.error("导出 Excel 失败", e);
            throw new RuntimeException("导出失败");
        }
    }
}
