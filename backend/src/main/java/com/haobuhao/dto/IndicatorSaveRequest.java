package com.haobuhao.dto;

import lombok.Data;

@Data
public class IndicatorSaveRequest {
    private String name;
    private Long dimensionId;
    private Long subCategoryId;
    private String formulaDesc;
    private String unit;
    private String polarity;
    private String dataSource;
    private String extractionMethod;
    private Integer sortOrder;
}
