package com.cumt.foodreview.controller;

import com.cumt.foodreview.config.AdminRequired;
import com.cumt.foodreview.service.ExcelExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@Tag(name = "管理端 · 数据导出")
@RestController
@RequestMapping("/api/admin/export")
@AdminRequired
@RequiredArgsConstructor
public class AdminExportController {

    private static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ExcelExportService excelExportService;

    @Operation(summary = "导出用户数据 Excel")
    @GetMapping("/users")
    public ResponseEntity<byte[]> users(@RequestParam(required = false) String keyword) {
        byte[] data = excelExportService.exportUsers(keyword);
        return xlsxResponse(data, "矿大外卖用户列表.xlsx");
    }

    @Operation(summary = "导出帖子数据 Excel")
    @GetMapping("/posts")
    public ResponseEntity<byte[]> posts(@RequestParam(required = false) String keyword) {
        byte[] data = excelExportService.exportPosts(keyword);
        return xlsxResponse(data, "矿大外卖帖子列表.xlsx");
    }

    @Operation(summary = "导出评论数据 Excel")
    @GetMapping("/comments")
    public ResponseEntity<byte[]> comments(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Long pid) {
        byte[] data = excelExportService.exportComments(keyword, pid);
        return xlsxResponse(data, "矿大外卖评论列表.xlsx");
    }

    private ResponseEntity<byte[]> xlsxResponse(byte[] data, String filename) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(XLSX)
                .body(data);
    }
}
