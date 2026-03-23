package com.haobuhao.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class IndicatorExportDTO {

    @ExcelProperty("指标名称")
    private String indicatorName;

    @ExcelProperty("维度")
    private String dimension;

    @ExcelProperty("小类")
    private String subCategory;

    @ExcelProperty("单位")
    private String unit;

    @ExcelProperty("指标性质")
    private String polarity;

    @ExcelProperty("实际值")
    private BigDecimal actualValue;

    @ExcelProperty("定性值")
    private String qualitativeValue;

    @ExcelProperty("得分")
    private BigDecimal score;

    @ExcelProperty("部门平均")
    private BigDecimal departmentAvgScore;

    @ExcelProperty("权重")
    private BigDecimal weight;
}
