package com.haobuhao.controller;

import com.haobuhao.common.Result;
import com.haobuhao.entity.EvaluatedSystem;
import com.haobuhao.service.SystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/systems")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    @GetMapping
    public Result<List<EvaluatedSystem>> list() {
        return Result.ok(systemService.list());
    }

    @PostMapping
    public Result<EvaluatedSystem> create(@RequestBody EvaluatedSystem system) {
        return Result.ok(systemService.create(system));
    }

    @PutMapping("/{id}")
    public Result<EvaluatedSystem> update(@PathVariable Long id, @RequestBody EvaluatedSystem system) {
        return Result.ok(systemService.update(id, system));
    }
}
