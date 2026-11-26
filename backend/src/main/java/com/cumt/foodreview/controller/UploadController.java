package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.config.LoginRequired;
import com.cumt.foodreview.service.UploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Tag(name = "图片上传")
@RestController
@RequestMapping("/api/upload")
@LoginRequired
@RequiredArgsConstructor
public class UploadController {

    private final UploadService uploadService;

    @Operation(summary = "上传图片（本地或阿里云 OSS）")
    @PostMapping
    public ApiResponse<Map<String, String>> upload(@RequestPart("file") MultipartFile file) {
        return ApiResponse.ok(Map.of("url", uploadService.store(file)));
    }
}
