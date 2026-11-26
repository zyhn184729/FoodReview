package com.cumt.foodreview.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long uid;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String role;
    private String status;
    private String securityQuestion;
    private String securityCodeHash;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
