package com.haobuhao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.haobuhao.entity.IndicatorData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface IndicatorDataMapper extends BaseMapper<IndicatorData> {

    List<Map<String, Object>> selectMinMaxByPeriod(@Param("periodId") Long periodId);

    List<Long> selectDistinctPeriodIds();
}
