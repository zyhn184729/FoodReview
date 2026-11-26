package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.common.UserContext;
import com.cumt.foodreview.config.LoginRequired;
import com.cumt.foodreview.dto.CommentCreateRequest;
import com.cumt.foodreview.dto.CommentVO;
import com.cumt.foodreview.dto.PostCreateRequest;
import com.cumt.foodreview.dto.PostVO;
import com.cumt.foodreview.service.CommentService;
import com.cumt.foodreview.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "帖子与评价")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final CommentService commentService;

    @Operation(summary = "推荐流 / 帖子列表")
    @GetMapping
    public ApiResponse<PageResult<PostVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) Long sid,
            @RequestParam(required = false) Long uid,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) Boolean featured) {
        return ApiResponse.ok(postService.feed(page, size, sid, uid, keyword, sort, featured));
    }

    @Operation(summary = "帖子详情")
    @GetMapping("/{pid}")
    public ApiResponse<PostVO> detail(@PathVariable Long pid) {
        return ApiResponse.ok(postService.detail(pid));
    }

    @Operation(summary = "评论列表（按时间正序）")
    @GetMapping("/{pid}/comments")
    public ApiResponse<List<CommentVO>> comments(@PathVariable Long pid) {
        return ApiResponse.ok(commentService.listByPost(pid));
    }

    @Operation(summary = "发布帖子")
    @LoginRequired
    @PostMapping
    public ApiResponse<PostVO> create(@Valid @RequestBody PostCreateRequest request) {
        return ApiResponse.ok(postService.create(UserContext.requireUid(), request));
    }

    @Operation(summary = "修改自己的帖子")
    @LoginRequired
    @PutMapping("/{pid}")
    public ApiResponse<PostVO> update(@PathVariable Long pid,
                                      @Valid @RequestBody PostCreateRequest request) {
        return ApiResponse.ok(postService.updateOwn(UserContext.requireUid(), pid, request));
    }

    @Operation(summary = "删除自己的帖子")
    @LoginRequired
    @DeleteMapping("/{pid}")
    public ApiResponse<Void> delete(@PathVariable Long pid) {
        postService.deleteOwn(UserContext.requireUid(), pid);
        return ApiResponse.ok();
    }

    @Operation(summary = "发表评论")
    @LoginRequired
    @PostMapping("/{pid}/comments")
    public ApiResponse<CommentVO> comment(@PathVariable Long pid,
                                          @Valid @RequestBody CommentCreateRequest request) {
        return ApiResponse.ok(commentService.create(UserContext.requireUid(), pid, request.getContent()));
    }
}
