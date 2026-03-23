package com.haobuhao.controller;

import com.haobuhao.common.Result;
import com.haobuhao.dto.WeightUpdateRequest;
import com.haobuhao.entity.WeightChangeLog;
import com.haobuhao.entity.WeightConfig;
import com.haobuhao.service.WeightService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weights")
@RequiredArgsConstructor
public class WeightController {

    private final WeightService weightService;

    @GetMapping
    public Result<List<WeightConfig>> getWeights() {
        return Result.ok(weightService.getWeights());
    }

    @PutMapping
    public Result<?> updateWeights(@RequestBody WeightUpdateRequest request, HttpServletRequest httpRequest) {
        String username = (String) httpRequest.getSession().getAttribute("username");
        weightService.updateWeights(request, username != null ? username : "system");
        return Result.ok();
    }

    @GetMapping("/history")
    public Result<List<WeightChangeLog>> getHistory(
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String targetId) {
        return Result.ok(weightService.getHistory(targetType, targetId));
    }
}
