package com.haobuhao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("weight_config")
public class WeightConfig {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String targetType;
    private String targetId;
    private BigDecimal weight;
    private LocalDateTime updatedAt;
}
