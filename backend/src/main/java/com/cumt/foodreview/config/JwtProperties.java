package com.cumt.foodreview.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /** HS256 签名密钥，长度至少 32 字符。生产环境请通过环境变量覆盖。 */
    private String secret = "comment-together-cumt-food-review-secret-key-2026";

    private long expireHours = 168;
}
