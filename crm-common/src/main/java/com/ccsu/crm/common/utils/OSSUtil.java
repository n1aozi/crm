/**
 * @author hellowolrd 2026-06-15
 * @description: 阿里云 OSS 工具类，提供文件上传、删除、URL 获取等功能
 */
package com.ccsu.crm.common.utils;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.model.DeleteObjectsRequest;
import com.aliyun.oss.model.PutObjectRequest;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;
import java.util.List;

/**
 * 阿里云 OSS 工具类
 * <p>
 * 从环境变量读取凭证：
 * - OSS_ACCESS_KEY_ID
 * - OSS_ACCESS_KEY_SECRET
 */
@Slf4j
@Component
public class OSSUtil {

    private static final String ENDPOINT = "https://oss-cn-shenzhen.aliyuncs.com";
    private static final String REGION = "cn-shenzhen";
    private static final String BUCKET_NAME = "crm-o";

    private OSS ossClient;

    @PostConstruct
    public void init() {
        try {
            EnvironmentVariableCredentialsProvider credentialsProvider =
                    CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();

            ClientBuilderConfiguration config = new ClientBuilderConfiguration();
            config.setSignatureVersion(SignVersion.V4);

            ossClient = OSSClientBuilder.create()
                    .endpoint(ENDPOINT)
                    .credentialsProvider(credentialsProvider)
                    .clientConfiguration(config)
                    .region(REGION)
                    .build();
            log.info("OSS client initialized successfully, bucket: {}", BUCKET_NAME);
        } catch (Exception e) {
            log.error("Failed to initialize OSS client", e);
            throw new RuntimeException("OSS client initialization failed", e);
        }
    }

    /**
     * 上传文件
     *
     * @param objectName OSS 中的对象完整路径（不包含 bucket 名称），例如 "images/avatar.jpg"
     * @param file       本地文件
     * @return 文件的可访问 URL
     */
    public String uploadFile(String objectName, File file) {
        try {
            PutObjectRequest request = new PutObjectRequest(BUCKET_NAME, objectName, file);
            ossClient.putObject(request);
            log.info("File uploaded successfully: {}", objectName);
            return getUrl(objectName);
        } catch (OSSException | ClientException e) {
            log.error("Failed to upload file: {}", objectName, e);
            throw new RuntimeException("OSS upload failed: " + objectName, e);
        }
    }

    /**
     * 上传字节数组
     *
     * @param objectName OSS 中的对象完整路径
     * @param data       文件字节数组
     * @return 文件的可访问 URL
     */
    public String uploadBytes(String objectName, byte[] data) {
        return uploadStream(objectName, new ByteArrayInputStream(data));
    }

    /**
     * 上传字节数组，返回 objectName（用于数据库存储）
     */
    public String uploadBytesAndReturnName(String objectName, byte[] data) {
        return uploadStreamAndReturnName(objectName, new ByteArrayInputStream(data));
    }

    /**
     * 上传输入流
     *
     * @param objectName   OSS 中的对象完整路径
     * @param inputStream  文件输入流
     * @return 文件的可访问 URL
     */
    public String uploadStream(String objectName, InputStream inputStream) {
        try {
            PutObjectRequest request = new PutObjectRequest(BUCKET_NAME, objectName, inputStream);
            ossClient.putObject(request);
            log.info("Stream uploaded successfully: {}", objectName);
            return getUrl(objectName);
        } catch (OSSException | ClientException e) {
            log.error("Failed to upload stream: {}", objectName, e);
            throw new RuntimeException("OSS upload failed: " + objectName, e);
        }
    }

    /**
     * 上传输入流，返回 objectName（用于数据库存储）
     */
    public String uploadStreamAndReturnName(String objectName, InputStream inputStream) {
        try {
            PutObjectRequest request = new PutObjectRequest(BUCKET_NAME, objectName, inputStream);
            ossClient.putObject(request);
            log.info("Stream uploaded successfully: {}", objectName);
            return objectName;
        } catch (OSSException | ClientException e) {
            log.error("Failed to upload stream: {}", objectName, e);
            throw new RuntimeException("OSS upload failed: " + objectName, e);
        }
    }

    /**
     * 将 objectName 注入为可访问的 URL
     * 如果 avatar 存储的是 objectName（不含 http），则转换为预签名 URL
     */
    public String injectUrl(String objectName) {
        if (objectName == null || objectName.isEmpty() || objectName.startsWith("http")) {
            return objectName;
        }
        // 去除前导斜杠，避免生成 %2F 导致 URL 错误
        if (objectName.startsWith("/")) {
            objectName = objectName.substring(1);
        }
        return getUrl(objectName);
    }

    /**
     * 删除文件
     *
     * @param objectName OSS 中的对象完整路径
     */
    public void deleteFile(String objectName) {
        try {
            ossClient.deleteObject(BUCKET_NAME, objectName);
            log.info("File deleted successfully: {}", objectName);
        } catch (OSSException | ClientException e) {
            log.error("Failed to delete file: {}", objectName, e);
            throw new RuntimeException("OSS delete failed: " + objectName, e);
        }
    }

    /**
     * 批量删除文件
     *
     * @param objectNames OSS 中的对象完整路径列表
     */
    public void deleteFiles(List<String> objectNames) {
        try {
            DeleteObjectsRequest request = new DeleteObjectsRequest(BUCKET_NAME);
            request.setKeys(objectNames);
            ossClient.deleteObjects(request);
            log.info("Files deleted successfully: {}", objectNames);
        } catch (OSSException | ClientException e) {
            log.error("Failed to delete files: {}", objectNames, e);
            throw new RuntimeException("OSS batch delete failed", e);
        }
    }

    /**
     * 获取文件的可访问 URL（默认 1 小时有效期）
     *
     * @param objectName OSS 中的对象完整路径
     * @return 文件的 URL 字符串
     */
    public String getUrl(String objectName) {
        Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000L);
        URL url = ossClient.generatePresignedUrl(BUCKET_NAME, objectName, expiration);
        return url.toString();
    }

    /**
     * 获取文件的可访问 URL（自定义过期时间）
     *
     * @param objectName OSS 中的对象完整路径
     * @param expiration 过期时间
     * @return 文件的 URL 字符串
     */
    public String getUrl(String objectName, Date expiration) {
        URL url = ossClient.generatePresignedUrl(BUCKET_NAME, objectName, expiration);
        return url.toString();
    }

    /**
     * 判断文件是否存在
     *
     * @param objectName OSS 中的对象完整路径
     * @return 是否存在
     */
    public boolean doesObjectExist(String objectName) {
        try {
            return ossClient.doesObjectExist(BUCKET_NAME, objectName);
        } catch (OSSException | ClientException e) {
            log.error("Failed to check object existence: {}", objectName, e);
            return false;
        }
    }
}
