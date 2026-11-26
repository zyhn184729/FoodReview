package com.cumt.foodreview.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MerchantVO implements Serializable {
    private Long sid;
    private String name;
    private String image;
    private String description;
    private String category;
    private LocalDateTime createdAt;
    private BigDecimal avgRating;
    private Long postCount;
}
