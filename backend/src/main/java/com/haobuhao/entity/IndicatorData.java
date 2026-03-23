package com.haobuhao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("indicator_data")
public class IndicatorData {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long systemId;
    private Long periodId;
    private Long indicatorId;
    private BigDecimal actualValue;
    private String qualitativeValue;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
