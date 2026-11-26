package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.config.AdminRequired;
import com.cumt.foodreview.dto.PostFeaturedRequest;
import com.cumt.foodreview.dto.PostMerchantRequest;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 · 帖子管理")
@RestController
@RequestMapping("/api/admin/posts")
@AdminRequired
@RequiredArgsConstructor
public class AdminPostController {

    private final PostService postService;

    @Operation(summary = "帖子列表（按 pid 排序）")
    @GetMapping
    public ApiResponse<PageResult<PostVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long sid,
            @RequestParam(required = false) Boolean featured) {
        return ApiResponse.ok(postService.adminList(page, size, keyword, sid, featured));
    }

    @Operation(summary = "强制删除帖子及其全部评论")
    @DeleteMapping("/{pid}")
    public ApiResponse<Void> delete(@PathVariable Long pid) {
        postService.adminDelete(pid);
        return ApiResponse.ok();
    }

    @Operation(summary = "人工修改帖子关联商家")
    @PutMapping("/{pid}/merchant")
    public ApiResponse<PostVO> updateMerchant(@PathVariable Long pid,
                                              @RequestBody PostMerchantRequest request) {
        return ApiResponse.ok(postService.updateMerchant(pid, request.getSid()));
    }

    @Operation(summary = "强制解除帖子与商家的关联（仅管理端）")
    @PutMapping("/{pid}/unlink")
    public ApiResponse<PostVO> unlink(@PathVariable Long pid) {
        return ApiResponse.ok(postService.unlinkMerchant(pid));
    }

    @Operation(summary = "设置或取消站长精选")
    @PutMapping("/{pid}/featured")
    public ApiResponse<PostVO> updateFeatured(@PathVariable Long pid,
                                              @Valid @RequestBody PostFeaturedRequest request) {
        return ApiResponse.ok(postService.updateFeatured(pid, request.getFeatured()));
    }
}
