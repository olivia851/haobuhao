package com.haobuhao.controller;

import com.haobuhao.common.Result;
import com.haobuhao.entity.EvaluationPeriod;
import com.haobuhao.service.PeriodService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periods")
@RequiredArgsConstructor
public class PeriodController {

    private final PeriodService periodService;

    @GetMapping
    public Result<List<EvaluationPeriod>> list() {
        return Result.ok(periodService.list());
    }

    @PostMapping
    public Result<EvaluationPeriod> create(@RequestBody EvaluationPeriod period) {
        return Result.ok(periodService.create(period));
    }
}
