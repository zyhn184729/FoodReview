package com.cumt.foodreview.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RemoteImageRequest {

    @NotBlank(message = "请输入图片链接")
    private String url;
}
