package com.cumt.foodreview.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    private Long cid;
    private Long pid;
    private Long uid;
    private String content;
    private Integer deleted;
    private LocalDateTime createdAt;
}
