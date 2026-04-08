package com.jyx.healthsys.controller;

import com.aliyun.oss.OSS;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/ossfile")
@RequiredArgsConstructor
public class AliOssFileController {
    private final OSS ossClient;
    // 从配置文件读取参数
    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;
    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @PostMapping("/upload")
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 获取原始文件名并重命名，防止覆盖 (例如: a8b9c-test.png)
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = "expo/" + UUID.randomUUID().toString() + extension;

            // 2. 上传到阿里云 OSS
            ossClient.putObject(bucketName, objectName, file.getInputStream());

            // 3. 拼接 OSS 访问路径
            // 注意：endpoint 如果带了 https://，拼接时要切开
            String url = "https://" + bucketName + "." + endpoint.replace("https://", "") + "/" + objectName;

            result.put("code", 20000);
            result.put("message", "文件上传成功");
            result.put("data", url); // 将真实 URL 返回给前端
            return result;

        } catch (IOException e) {
            e.printStackTrace();
            result.put("code", 50000);
            result.put("message", "文件上传失败");
            return result;
        }
    }

}
