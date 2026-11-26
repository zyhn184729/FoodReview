package com.cumt.foodreview.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Merchant {
    private Long sid;
    private String name;
    private String image;
    private String description;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
