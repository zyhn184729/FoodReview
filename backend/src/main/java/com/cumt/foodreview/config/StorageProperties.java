package com.cumt.foodreview.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class StorageProperties {

    /** 本地上传目录，支持相对路径或绝对路径。 */
    private String uploadDir = "./uploads";

    /** 对外访问地址，用于拼接完整图片 URL；留空时返回相对地址。 */
    private String publicBaseUrl = "";

    private Oss oss = new Oss();

    @Data
    public static class Oss {
        private boolean enabled = false;
        private String endpoint = "";
        private String accessKeyId = "";
        private String accessKeySecret = "";
        private String bucket = "";
        private String publicBaseUrl = "";
    }
}
