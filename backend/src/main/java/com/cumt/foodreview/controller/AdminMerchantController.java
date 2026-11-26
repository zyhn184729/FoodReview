package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.config.AdminRequired;
import com.cumt.foodreview.dto.MerchantSaveRequest;
import com.cumt.foodreview.dto.MerchantVO;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.service.MerchantService;
import com.cumt.foodreview.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 · 商家管理")
@RestController
@RequestMapping("/api/admin/merchants")
@AdminRequired
@RequiredArgsConstructor
public class AdminMerchantController {

    private final MerchantService merchantService;
    private final PostService postService;

    @Operation(summary = "商家列表")
    @GetMapping
    public ApiResponse<PageResult<MerchantVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "sid") String sort) {
        return ApiResponse.ok(merchantService.list(page, size, keyword, sort));
    }

    @Operation(summary = "商家详情（管理视角）")
    @GetMapping("/{sid}")
    public ApiResponse<MerchantVO> detail(@PathVariable Long sid) {
        return ApiResponse.ok(merchantService.detail(sid));
    }

    @Operation(summary = "商家关联帖子")
    @GetMapping("/{sid}/posts")
    public ApiResponse<PageResult<PostVO>> posts(
            @PathVariable Long sid,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(postService.feed(page, size, sid, null, null, "newest", null));
    }

    @Operation(summary = "新增商家")
    @PostMapping
    public ApiResponse<MerchantVO> create(@Valid @RequestBody MerchantSaveRequest request) {
        return ApiResponse.ok(merchantService.create(request));
    }

    @Operation(summary = "编辑商家")
    @PutMapping("/{sid}")
    public ApiResponse<MerchantVO> update(@PathVariable Long sid,
                                          @Valid @RequestBody MerchantSaveRequest request) {
        return ApiResponse.ok(merchantService.update(sid, request));
    }
}
