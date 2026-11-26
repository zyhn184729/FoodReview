package com.cumt.foodreview.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端评论视图：在普通评论信息之外补充所属帖子标题与作者信息。
 */
@Data
public class AdminCommentVO {
    private Long cid;
    private Long pid;
    private Long uid;
    private String content;
    private LocalDateTime createdAt;
    private String authorName;
    private String authorAvatar;
    private String authorStatus;
    private String postTitle;
}
