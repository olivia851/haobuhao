package com.haobuhao.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RadarChartResponse {

    private String systemName;
    private String periodName;
    private BigDecimal totalScore;
    private List<DimensionScore> dimensions;

    @Data
    public static class DimensionScore {
        private String name;
        private BigDecimal score;
        private BigDecimal departmentAvg;
    }
}
