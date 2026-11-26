package com.cumt.foodreview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostCreateRequest {

    @NotBlank(message = "请填写标题")
    @Size(max = 80, message = "标题最多 80 个字符")
    private String title;

    @NotBlank(message = "请填写评价正文")
    @Size(max = 5000, message = "正文最多 5000 个字符")
    private String content;

    @NotNull(message = "请选择星级")
    @Min(value = 1, message = "星级最低为 1 星")
    @Max(value = 5, message = "星级最高为 5 星")
    private Integer rating;

    private Long sid;

    @Size(max = 9, message = "最多上传 9 张图片")
    private List<String> images;
}
