package com.haobuhao.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class IndicatorTemplateDTO {

    @ExcelProperty("指标ID")
    @ColumnWidth(10)
    private Long indicatorId;

    @ExcelProperty("指标名称")
    @ColumnWidth(30)
    private String indicatorName;

    @ExcelProperty("维度")
    @ColumnWidth(10)
    private String dimension;

    @ExcelProperty("单位")
    @ColumnWidth(12)
    private String unit;

    @ExcelProperty("指标性质")
    @ColumnWidth(12)
    private String polarity;

    @ExcelProperty("定性选项(参考)")
    @ColumnWidth(30)
    private String qualitativeOptions;

    @ExcelProperty("实际值")
    @ColumnWidth(15)
    private java.math.BigDecimal actualValue;

    @ExcelProperty("定性值")
    @ColumnWidth(15)
    private String qualitativeValue;
}
