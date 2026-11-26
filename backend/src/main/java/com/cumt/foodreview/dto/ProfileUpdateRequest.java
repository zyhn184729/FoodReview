package com.cumt.foodreview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileUpdateRequest {

    @NotBlank(message = "昵称不能为空")
    @Size(max = 20, message = "昵称最多 20 个字符")
    private String nickname;

    @Size(max = 500, message = "头像地址过长")
    private String avatar;
}
