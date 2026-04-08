package com.jyx;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.jyx.config.RestTemplateConfig;
import com.jyx.utils.HttpUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = {RestTemplateConfig.class, HttpUtil.class})
public class TestBaidu {
    @Autowired
    private HttpUtil httpUtil;
    @Value("${baidu.ak}")
    private String ak;
    @Test
    public void weather(){
      String url=String.format("https://api.map.baidu.com/location/ip?ip=39.144.55.98&coor=bd09ll&ak=%s",ak);
        String s = httpUtil.get(url);
        JSONObject jsonObject = JSONUtil.parseObj(s);
        System.out.println(jsonObject);

        String adcode = jsonObject.getByPath("content.address_detail.adcode", String.class);
        //获取当地天气
        String dataType="now";
        String weatherUrl=String.format("https://api.map.baidu.com/weather/v1/?district_id=%s&data_type=%s&ak=%s",adcode,dataType,ak);
        String res = httpUtil.get(weatherUrl);
        System.out.println(res);
        JSONObject weatherJson = JSONUtil.parseObj(res);
        String weather = weatherJson.getByPath("result.now", String.class);
        System.out.println(weather);
    }
}
//优化代码
//package com.jyx;
//
//import cn.hutool.core.util.ObjUtil;
//import cn.hutool.core.util.StrUtil;
//import cn.hutool.json.JSONObject;
//import cn.hutool.json.JSONUtil;
//import com.jyx.config.RestTemplateConfig;
//import com.jyx.utils.HttpUtil;
//import lombok.extern.slf4j.Slf4j; // 记得添加 lombok 依赖
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.test.context.SpringBootTest;
//
//@Slf4j // 替代 System.out.println
//@SpringBootTest(classes = {RestTemplateConfig.class, HttpUtil.class})
//public class TestBaidu {
//
//    @Autowired
//    private HttpUtil httpUtil;
//
//    @Value("${baidu.ak}")
//    private String ak;
//
//    @Test
//    public void weather() {
//        // 1. 构造请求地址
//        String ip = "39.144.55.98";
//        String locUrl = String.format("https://api.map.baidu.com/location/ip?ip=%s&coor=bd09ll&ak=%s", ip, ak);
//
//        try {
//            // 2. 获取定位信息
//            String locRes = httpUtil.get(locUrl);
//            if (StrUtil.isBlank(locRes)) {
//                log.warn("定位接口请求失败，返回为空，IP: {}", ip);
//                return;
//            }
//
//            JSONObject locJson = JSONUtil.parseObj(locRes);
//            // 百度 API 成功状态码通常为 0
//            if (locJson.getInt("status") != 0) {
//                log.error("百度定位业务异常，错误码：{}，错误信息：{}", locJson.get("status"), locJson.get("message"));
//                return;
//            }
//
//            // 3. 提取 adcode (使用 getByPath 配合非空校验)
//            String adcode = locJson.getByPath("content.address_detail.adcode", String.class);
//            if (StrUtil.isEmpty(adcode)) {
//                log.warn("未能从定位结果中获取 adcode，IP: {}", ip);
//                return;
//            }
//
//            // 4. 获取天气信息
//            String weatherUrl = String.format("https://api.map.baidu.com/weather/v1/?district_id=%s&data_type=now&ak=%s", adcode, ak);
//            String weatherRes = httpUtil.get(weatherUrl);
//
//            if (StrUtil.isBlank(weatherRes)) {
//                log.warn("天气接口请求失败，adcode: {}", adcode);
//                return;
//            }
//
//            JSONObject weatherJson = JSONUtil.parseObj(weatherRes);
//            if (weatherJson.getInt("status") != 0) {
//                log.error("百度天气业务异常，adcode: {}", adcode);
//                return;
//            }
//
//            // 5. 提取最终数据
//            Object nowWeather = weatherJson.getByPath("result.now");
//            if (ObjUtil.isNotNull(nowWeather)) {
//                log.info("天气获取成功: {}", nowWeather);
//                // 这里可以后续进行数据库保存或业务跳转
//            }
//
//        } catch (Exception e) {
//            // 捕获网络超时、连接拒绝、解析崩溃等不可预知异常
//            log.error("天气获取流程发生严重系统异常", e);
//        }
//    }
//}