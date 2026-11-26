package com.cumt.foodreview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantSaveRequest {

    @NotBlank(message = "商家名称不能为空")
    @Size(max = 60, message = "商家名称最多 60 个字符")
    private String name;

    @Size(max = 500, message = "图片地址过长")
    private String image;

    @Size(max = 200, message = "商家简介最多 200 个字符")
    private String description;

    @Size(max = 20, message = "商家分类最多 20 个字符")
    private String category;
}
