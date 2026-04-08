package com.jyx.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
public class HttpUtil {

    private final RestTemplate restTemplate;

    @Autowired
    public HttpUtil(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 发送普通 GET 请求
     *
     * @param url 请求地址
     * @return 响应字符串
     */
    public String get(String url) {
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        return response.getBody();
    }

    /**
     * 发送带参数的 GET 请求
     *
     * @param url    请求地址
     * @param params Query 参数
     * @return 响应字符串
     */
    public String get(String url, Map<String, String> params) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
        if (params != null && !params.isEmpty()) {
            params.forEach(builder::queryParam);
        }
        String finalUrl = builder.toUriString();
        ResponseEntity<String> response = restTemplate.getForEntity(finalUrl, String.class);
        return response.getBody();
    }

    /**
     * 发送 POST 请求 (发送 JSON 数据)
     *
     * @param url         请求地址
     * @param requestBody 请求体对象 (会自动序列化为 JSON)
     * @return 响应字符串
     */
    public String postJson(String url, Object requestBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
        return response.getBody();
    }

    /**
     * 发送 POST 请求 (发送表单数据 - x-www-form-urlencoded)
     *
     * @param url      请求地址
     * @param formData 表单数据
     * @return 响应字符串
     */
    public String postForm(String url, MultiValueMap<String, String> formData) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
        return response.getBody();
    }

    /**
     * 发送带自定义 Header 的 POST 请求 (JSON 数据)
     *
     * @param url         请求地址
     * @param requestBody 请求体对象
     * @param headers     自定义请求头
     * @return 响应字符串
     */
    public String postWithHeaders(String url, Object requestBody, HttpHeaders headers) {
        if (headers.getContentType() == null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        HttpEntity<Object> requestEntity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
        return response.getBody();
    }
}