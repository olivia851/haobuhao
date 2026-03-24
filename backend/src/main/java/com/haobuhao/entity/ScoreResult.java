package com.haobuhao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("score_result")
public class ScoreResult {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long systemId;
    private Long periodId;
    private Long indicatorId;
    private Long dimensionId;
    private String scoreType;
    private BigDecimal score;
    private Integer weightVersion;
    private LocalDateTime calculatedAt;
}
