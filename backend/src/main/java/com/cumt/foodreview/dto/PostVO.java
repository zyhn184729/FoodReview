package com.cumt.foodreview.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostVO implements Serializable {
    private Long pid;
    private Long uid;
    private Long sid;
    private String title;
    private String content;
    private Integer rating;
    private Integer deleted;
    private Integer featured;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String authorName;
    private String authorAvatar;
    private String authorStatus;
    private String merchantName;
    private Long commentCount;
    @JsonIgnore
    private String imagesJson;
    private List<String> images;
}
