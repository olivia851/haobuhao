package com.haobuhao.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class IndicatorDataSaveRequest {

    private Long systemId;
    private Long periodId;
    private List<Item> items;

    @Data
    public static class Item {
        private Long indicatorId;
        private BigDecimal actualValue;
        private String qualitativeValue;
    }
}
