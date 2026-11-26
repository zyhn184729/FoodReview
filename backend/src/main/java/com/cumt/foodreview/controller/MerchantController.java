package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.dto.MerchantVO;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.service.MerchantService;
import com.cumt.foodreview.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "商家")
@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final PostService postService;

    @Operation(summary = "商家列表，支持 sid / 星级 / 名称排序")
    @GetMapping
    public ApiResponse<PageResult<MerchantVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "9") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "sid") String sort) {
        return ApiResponse.ok(merchantService.list(page, size, keyword, sort));
    }

    @Operation(summary = "商家下拉选项")
    @GetMapping("/options")
    public ApiResponse<List<MerchantVO>> options(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(merchantService.options(keyword));
    }

    @Operation(summary = "商家详情")
    @GetMapping("/{sid}")
    public ApiResponse<MerchantVO> detail(@PathVariable Long sid) {
        return ApiResponse.ok(merchantService.detail(sid));
    }

    @Operation(summary = "商家关联帖子")
    @GetMapping("/{sid}/posts")
    public ApiResponse<PageResult<PostVO>> posts(
            @PathVariable Long sid,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size) {
        merchantService.detail(sid);
        return ApiResponse.ok(postService.feed(page, size, sid, null, null, "newest", null));
    }
}
