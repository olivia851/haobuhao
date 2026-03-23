package com.haobuhao.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class IndicatorDataResponse {
    private Long id;
    private Long indicatorId;
    private String indicatorName;
    private String dimension;
    private String polarity;
    private String unit;
    private String qualitativeOptions;
    private BigDecimal actualValue;
    private String qualitativeValue;
}
