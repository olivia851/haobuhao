package com.haobuhao.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScoreDetailResponse {
    private String indicatorName;
    private String dimension;
    private String subCategory;
    private String unit;
    private String polarity;
    private BigDecimal actualValue;
    private String qualitativeValue;
    private BigDecimal score;
    private BigDecimal departmentAvgScore;
    private BigDecimal weight;
}
