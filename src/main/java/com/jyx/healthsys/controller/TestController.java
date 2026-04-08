package com.jyx.healthsys.controller;

import com.jyx.utils.IpUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {
    @GetMapping("list")
    public  void  test(@RequestHeader Map<String,String> headers){
        headers.forEach((key,value)->{
            System.out.println("Header:"+key+":"+value);
        });
    }
    @GetMapping("ip")
    public void getIp(HttpServletRequest request){
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()){
            String key = headerNames.nextElement();
            String value = request.getHeader(key);
            System.out.println(key+" "+value);
        }
        String realIp = IpUtils.getRealIp(request);
        System.out.println(realIp);

    }
}
