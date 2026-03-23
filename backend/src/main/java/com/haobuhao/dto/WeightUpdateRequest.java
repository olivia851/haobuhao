package com.haobuhao.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class WeightUpdateRequest {

    private List<WeightItem> items;

    @Data
    public static class WeightItem {
        private String targetType;
        private String targetId;
        private BigDecimal weight;
    }
}
