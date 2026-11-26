package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.PageResult;
import com.cumt.foodreview.common.UserContext;
import com.cumt.foodreview.config.LoginRequired;
import com.cumt.foodreview.dto.*;
import com.cumt.foodreview.service.AuthService;
import com.cumt.foodreview.service.CommentService;
import com.cumt.foodreview.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "个人中心")
@RestController
@RequestMapping("/api/me")
@LoginRequired
@RequiredArgsConstructor
public class MeController {

    private final AuthService authService;
    private final PostService postService;
    private final CommentService commentService;

    @Operation(summary = "当前用户信息")
    @GetMapping
    public ApiResponse<UserVO> me() {
        return ApiResponse.ok(authService.me(UserContext.requireUid()));
    }

    @Operation(summary = "我的帖子")
    @GetMapping("/posts")
    public ApiResponse<PageResult<PostVO>> myPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(postService.feed(page, size, null, UserContext.requireUid(), null, "newest", null));
    }

    @Operation(summary = "我的评论")
    @GetMapping("/comments")
    public ApiResponse<List<MyCommentVO>> myComments() {
        return ApiResponse.ok(commentService.mine(UserContext.requireUid()));
    }

    @Operation(summary = "修改头像和昵称")
    @PutMapping("/profile")
    public ApiResponse<UserVO> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return ApiResponse.ok(authService.updateProfile(UserContext.requireUid(), request));
    }

    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        authService.changePassword(UserContext.requireUid(), request);
        return ApiResponse.ok();
    }
}
