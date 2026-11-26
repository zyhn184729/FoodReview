package com.cumt.foodreview.service;

import com.cumt.foodreview.common.BusinessException;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.Timeout;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * 管理端图片链接导入：使用 Apache HttpClient 下载远程图片，
 * 校验类型与大小后交给统一的 UploadService 存储。
 */
@Service
@RequiredArgsConstructor
public class RemoteImageService {

    private final UploadService uploadService;

    private final CloseableHttpClient httpClient = HttpClients.custom()
            .setDefaultRequestConfig(RequestConfig.custom()
                    .setConnectTimeout(Timeout.ofSeconds(10))
                    .setResponseTimeout(Timeout.ofSeconds(20))
                    .setRedirectsEnabled(true)
                    .build())
            .build();

    public String importImage(String url) {
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) {
            throw new BusinessException("仅支持 http(s) 图片链接");
        }
        HttpGet request = new HttpGet(url);
        request.setHeader("User-Agent", "CommentTogether-ImageImporter/1.0");
        try (var response = httpClient.execute(request)) {
            int status = response.getCode();
            if (status < 200 || status >= 300) {
                throw new BusinessException("远程图片请求失败，HTTP " + status);
            }
            if (response.getEntity() == null) {
                throw new BusinessException("远程地址没有返回内容");
            }
            String contentType = response.getFirstHeader("Content-Type") == null
                    ? "" : response.getFirstHeader("Content-Type").getValue().toLowerCase(Locale.ROOT);
            if (!contentType.startsWith("image/")) {
                throw new BusinessException("远程地址返回的不是图片");
            }
            if (response.getEntity().getContentLength() > 10 * 1024 * 1024L) {
                throw new BusinessException("远程图片超过 10MB");
            }
            byte[] data = EntityUtils.toByteArray(response.getEntity());
            if (data.length > 10 * 1024 * 1024L || data.length == 0) {
                throw new BusinessException("远程图片为空或超过 10MB");
            }
            return uploadService.storeBytes(data, contentType, url);
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("远程图片下载失败：" + ex.getMessage());
        }
    }

    @PreDestroy
    public void close() throws Exception {
        httpClient.close();
    }
}
