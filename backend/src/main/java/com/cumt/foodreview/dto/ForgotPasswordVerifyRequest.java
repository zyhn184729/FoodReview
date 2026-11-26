package com.cumt.foodreview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ForgotPasswordVerifyRequest {

    @NotBlank(message = "请输入用户名")
    private String username;

    @NotBlank(message = "请选择密保问题")
    @Pattern(regexp = "^(STUDENT_ID|CUSTOM)$", message = "密保问题类型不正确")
    private String securityQuestion;

    @NotBlank(message = "请输入密保码")
    @Size(min = 4, max = 32, message = "密保码长度需为 4-32 位")
    private String securityCode;
}
