package com.cumt.foodreview.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Post {
    private Long pid;
    private Long uid;
    private Long sid;
    private String title;
    private String content;
    private Integer rating;
    private String images;
    private Integer deleted;
    private Integer featured;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
