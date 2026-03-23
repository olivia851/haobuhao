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
    private String dimension;
    private String category;
    private String subCategory;
    private String formulaDesc;
    private String unit;
    private String polarity;
    private String dataSource;
    private Integer sortOrder;
    private String qualitativeOptions;
}
