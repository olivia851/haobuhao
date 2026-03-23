package com.haobuhao.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class IndicatorImportDTO {

    @ExcelProperty("指标ID")
    private Long indicatorId;

    @ExcelProperty("指标名称")
    private String indicatorName;

    @ExcelProperty("维度")
    private String dimension;

    @ExcelProperty("单位")
    private String unit;

    @ExcelProperty("指标性质")
    private String polarity;

    @ExcelProperty("实际值")
    private BigDecimal actualValue;

    @ExcelProperty("定性值")
    private String qualitativeValue;
}
