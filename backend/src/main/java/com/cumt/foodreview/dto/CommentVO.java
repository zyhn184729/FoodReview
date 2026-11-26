package com.cumt.foodreview.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long cid;
    private Long pid;
    private Long uid;
    private String content;
    private LocalDateTime createdAt;
    private String authorName;
    private String authorAvatar;
    private String authorStatus;
}
