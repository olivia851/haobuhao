package com.haobuhao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("weight_change_log")
public class WeightChangeLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String targetType;
    private String targetId;
    private BigDecimal oldWeight;
    private BigDecimal newWeight;
    private Integer version;
    private String changedBy;
    private LocalDateTime changedAt;
}
