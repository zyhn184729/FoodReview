package com.cumt.foodreview.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostFeaturedRequest {

    @NotNull(message = "请选择是否设为精华")
    private Boolean featured;
}
