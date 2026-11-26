package com.cumt.foodreview.dto;

public record AuthResponse(String token, long expiresIn, UserVO user) {
}
