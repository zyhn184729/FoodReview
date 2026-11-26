package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.config.AdminRequired;
import com.cumt.foodreview.dto.AdminCommentVO;
import com.cumt.foodreview.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理端 · 评论管理")
@RestController
@RequestMapping("/api/admin/comments")
@AdminRequired
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    @Operation(summary = "评论列表（按 CID 排序）")
    @GetMapping
    public ApiResponse<PageResult<AdminCommentVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long pid) {
        return ApiResponse.ok(commentService.adminList(page, size, keyword, pid));
    }

    @Operation(summary = "管理端删除评论（软删除并实时通知前端）")
    @DeleteMapping("/{cid}")
    public ApiResponse<Void> delete(@PathVariable Long cid) {
        commentService.adminDelete(cid);
        return ApiResponse.ok();
    }
}
