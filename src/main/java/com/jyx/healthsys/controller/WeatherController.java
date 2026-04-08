package com.jyx.healthsys.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.Weather;
import com.jyx.utils.HttpUtil;
import com.jyx.utils.IpUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

import static com.jyx.Data_unification.Unification.success;

@Slf4j
@RestController
@RequestMapping("weather")
@RequiredArgsConstructor
public class WeatherController {
    private final HttpUtil httpUtil;
    @Value("${baidu.ak}")
    private String ak;
    @GetMapping
    public Unification<Weather>  getWeather(HttpServletRequest request) {
        //TODO 有时间写入service
        String  ip= IpUtils.getRealIp(request);
//        String ip = "111.206.214.37";
        String locUrl = String.format("https://api.map.baidu.com/location/ip?ip=%s&coor=bd09ll&ak=%s", ip, ak);
        try {
            // 2. 获取定位信息
            String locRes = httpUtil.get(locUrl);
            if (StrUtil.isBlank(locRes)) {
                log.warn("定位接口请求失败，返回为空，IP: {}", ip);
                return Unification.fail();
            }

            JSONObject locJson = JSONUtil.parseObj(locRes);
            // 百度 API 成功状态码通常为 0
            if (locJson.getInt("status") != 0) {
                log.error("百度定位业务异常，错误码：{}，错误信息：{}", locJson.get("status"), locJson.get("message"));
                return Unification.fail();
            }

            // 3. 提取 adcode (使用 getByPath 配合非空校验)
            String adcode = locJson.getByPath("content.address_detail.adcode", String.class);
            if (StrUtil.isEmpty(adcode)) {
                log.warn("未能从定位结果中获取 adcode，IP: {}", ip);
                return Unification.fail();
            }

            // 4. 获取天气信息
            String weatherUrl = String.format("https://api.map.baidu.com/weather/v1/?district_id=%s&data_type=now&ak=%s", adcode, ak);
            String weatherRes = httpUtil.get(weatherUrl);

            if (StrUtil.isBlank(weatherRes)) {
                log.warn("天气接口请求失败，adcode: {}", adcode);
                return Unification.fail();
            }

            JSONObject weatherJson = JSONUtil.parseObj(weatherRes);
            if (weatherJson.getInt("status") != 0) {
                log.error("百度天气业务异常，adcode: {}", adcode);
                return Unification.fail();
            }

            // 5. 提取最终数据
            JSONObject jsonObject = weatherJson.getJSONObject("result").getJSONObject("now");
            Weather weather = jsonObject.toBean(Weather.class);
            return Unification.success(weather);


        } catch (Exception e) {
            // 捕获网络超时、连接拒绝、解析崩溃等不可预知异常
            log.error("天气获取流程发生严重系统异常", e);
            return  Unification.fail();
        }
    }
}
