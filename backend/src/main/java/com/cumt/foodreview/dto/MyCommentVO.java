package com.cumt.foodreview.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MyCommentVO {
    private Long cid;
    private Long pid;
    private String postTitle;
    private String content;
    private LocalDateTime createdAt;
}
