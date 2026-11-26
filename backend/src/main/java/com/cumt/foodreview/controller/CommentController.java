package com.cumt.foodreview.controller;

import com.cumt.foodreview.common.ApiResponse;
import com.cumt.foodreview.common.UserContext;
import com.cumt.foodreview.config.LoginRequired;
import com.cumt.foodreview.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "评论")
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "删除自己的评论")
    @LoginRequired
    @DeleteMapping("/{cid}")
    public ApiResponse<Void> delete(@PathVariable Long cid) {
        commentService.deleteOwn(UserContext.requireUid(), cid);
        return ApiResponse.ok();
    }
}
