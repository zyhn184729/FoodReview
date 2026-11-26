package com.cumt.foodreview.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.cumt.foodreview.common.BusinessException;
import com.cumt.foodreview.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final DateTimeFormatter DIR_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM");

    private final StorageProperties properties;

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        if (file.getSize() > 10 * 1024 * 1024L) {
            throw new BusinessException("图片大小不能超过 10MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new BusinessException("只支持上传图片文件");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持 jpg、png、webp、gif 格式");
        }

        String objectName = LocalDate.now().format(DIR_FORMAT) + "/" + UUID.randomUUID() + "." + extension;

        if (properties.getOss().isEnabled()) {
            return uploadToOss(file, objectName);
        }

        Path root = Paths.get(properties.getUploadDir()).toAbsolutePath().normalize();
        Path target = root.resolve(objectName).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException("非法的文件路径");
        }
        try {
            Files.createDirectories(target.getParent());
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            log.error("Failed to save upload file", ex);
            throw new BusinessException("图片保存失败，请检查上传目录权限");
        }

        String relative = "/uploads/" + objectName;
        if (properties.getPublicBaseUrl() != null && !properties.getPublicBaseUrl().isBlank()) {
            return properties.getPublicBaseUrl().replaceAll("/+$", "") + relative;
        }
        return relative;
    }

    /**
     * 保存远程导入的图片字节，沿用与普通上传相同的目录和 OSS 策略。
     */
    public String storeBytes(byte[] data, String contentType, String sourceHint) {
        if (data == null || data.length == 0) {
            throw new BusinessException("图片内容为空");
        }
        if (data.length > 10 * 1024 * 1024L) {
            throw new BusinessException("图片大小不能超过 10MB");
        }
        String extension = extensionFromContentType(contentType);
        if (extension == null) {
            throw new BusinessException("远程图片格式不受支持，仅支持 jpg、png、webp、gif");
        }
        String objectName = LocalDate.now().format(DIR_FORMAT) + "/" + UUID.randomUUID() + "." + extension;

        if (properties.getOss().isEnabled()) {
            return uploadBytesToOss(data, contentType, objectName);
        }

        Path root = Paths.get(properties.getUploadDir()).toAbsolutePath().normalize();
        Path target = root.resolve(objectName).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException("非法的文件路径");
        }
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, data);
        } catch (IOException ex) {
            log.error("Failed to save imported image", ex);
            throw new BusinessException("图片保存失败，请检查上传目录权限");
        }
        String relative = "/uploads/" + objectName;
        if (properties.getPublicBaseUrl() != null && !properties.getPublicBaseUrl().isBlank()) {
            return properties.getPublicBaseUrl().replaceAll("/+$", "") + relative;
        }
        return relative;
    }

    private String uploadBytesToOss(byte[] data, String contentType, String objectName) {
        StorageProperties.Oss oss = properties.getOss();
        validateOss(oss);
        OSS client = new OSSClientBuilder().build(
                oss.getEndpoint(), oss.getAccessKeyId(), oss.getAccessKeySecret());
        try (InputStream inputStream = new ByteArrayInputStream(data)) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(data.length);
            client.putObject(oss.getBucket(), objectName, inputStream, metadata);
        } catch (IOException ex) {
            throw new BusinessException("图片上传到 OSS 失败");
        } finally {
            client.shutdown();
        }
        return ossPublicUrl(oss, objectName);
    }

    private void validateOss(StorageProperties.Oss oss) {
        if (oss.getEndpoint().isBlank() || oss.getAccessKeyId().isBlank()
                || oss.getAccessKeySecret().isBlank() || oss.getBucket().isBlank()) {
            throw new BusinessException("OSS 配置不完整，请检查 application.yml");
        }
    }

    private String ossPublicUrl(StorageProperties.Oss oss, String objectName) {
        String base = oss.getPublicBaseUrl();
        if (base == null || base.isBlank()) {
            base = "https://" + oss.getBucket() + "." + oss.getEndpoint().replaceAll("^https?://", "");
        }
        return base.replaceAll("/+$", "") + "/" + objectName;
    }

    private String extensionFromContentType(String contentType) {
        if (contentType == null) {
            return null;
        }
        String value = contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
        return switch (value) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            default -> null;
        };
    }

    private String uploadToOss(MultipartFile file, String objectName) {
        StorageProperties.Oss oss = properties.getOss();
        validateOss(oss);
        OSS client = new OSSClientBuilder().build(
                oss.getEndpoint(), oss.getAccessKeyId(), oss.getAccessKeySecret());
        try (InputStream inputStream = file.getInputStream()) {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(file.getContentType());
            metadata.setContentLength(file.getSize());
            client.putObject(oss.getBucket(), objectName, inputStream, metadata);
        } catch (IOException ex) {
            throw new BusinessException("图片上传到 OSS 失败");
        } finally {
            client.shutdown();
        }
        return ossPublicUrl(oss, objectName);
    }

    private String extensionOf(String filename) {
        if (filename == null) {
            return "";
        }
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        return filename.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
