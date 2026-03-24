package com.haobuhao.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ComparisonResponse {

    private String periodName;
    private List<SystemSummary> systems;
    private List<DimensionGroup> dimensions;

    @Data
    public static class SystemSummary {
        private Long systemId;
        private String systemName;
        private BigDecimal totalScore;
    }

    @Data
    public static class DimensionGroup {
        private Long dimensionId;
        private String dimensionName;
        /** systemId -> dimension score */
        private Map<Long, BigDecimal> dimensionScores;
        private List<IndicatorRow> indicators;
    }

    @Data
    public static class IndicatorRow {
        private Long indicatorId;
        private String indicatorName;
        private String unit;
        private String polarity;
        private Integer weight;
        /** systemId -> actual value */
        private Map<Long, BigDecimal> actualValues;
        /** systemId -> normalized score (0-100) */
        private Map<Long, BigDecimal> scores;
    }
}
