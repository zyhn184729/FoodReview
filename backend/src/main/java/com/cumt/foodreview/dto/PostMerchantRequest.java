package com.cumt.foodreview.dto;

import lombok.Data;

@Data
public class PostMerchantRequest {
    /** 传 null 表示解除关联。 */
    private Long sid;
}
