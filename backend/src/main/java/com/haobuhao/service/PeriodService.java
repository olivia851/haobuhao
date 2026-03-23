package com.haobuhao.service;

import com.haobuhao.entity.EvaluationPeriod;
import com.haobuhao.mapper.EvaluationPeriodMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PeriodService {

    private final EvaluationPeriodMapper periodMapper;

    public List<EvaluationPeriod> list() {
        return periodMapper.selectList(null);
    }

    public EvaluationPeriod create(EvaluationPeriod period) {
        period.setCreatedAt(LocalDateTime.now());
        periodMapper.insert(period);
        return period;
    }
}
