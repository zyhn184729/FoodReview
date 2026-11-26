package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.config.AdminRequired;
import com.cumt.foodreview.dto.StatsVO;
import com.cumt.foodreview.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端 · 数据看板")
@RestController
@RequestMapping("/api/admin/stats")
@AdminRequired
@RequiredArgsConstructor
public class AdminStatsController {

    private final StatsService statsService;

    @Operation(summary = "管理端总览统计")
    @GetMapping
    public ApiResponse<StatsVO> overview() {
        return ApiResponse.ok(statsService.overview());
    }
}
