package com.haobuhao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("indicator_definition")
public class IndicatorDefinition {

    @TableId(type = IdType.AUTO)
    private Long id;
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
