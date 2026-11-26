package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.config.AdminRequired;
import com.cumt.foodreview.dto.RemoteImageRequest;
import com.cumt.foodreview.service.RemoteImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "管理端 · 图片工具")
@RestController
@RequestMapping("/api/admin/media")
@AdminRequired
@RequiredArgsConstructor
public class AdminMediaController {

    private final RemoteImageService remoteImageService;

    @Operation(summary = "通过 URL 导入图片（Apache HttpClient）")
    @PostMapping("/import")
    public ApiResponse<Map<String, String>> importImage(@Valid @RequestBody RemoteImageRequest request) {
        return ApiResponse.ok(Map.of("url", remoteImageService.importImage(request.getUrl().trim())));
    }
}
