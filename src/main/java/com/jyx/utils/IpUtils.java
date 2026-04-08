package com.jyx.utils;


import javax.servlet.http.HttpServletRequest;

public class IpUtils {

    /**
     * 获取用户真实 IP 地址
     */
    public static String getRealIp(HttpServletRequest request) {
        String ip = null;

        // 1. 尝试从 X-Forwarded-For 获取（最常用）
        ip = request.getHeader("X-Forwarded-For");

        // 2. 尝试从其他代理可能设置的头中获取
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }

        // 3. 如果上面所有的头都没有获取到，说明没有经过代理，直接取直连的 IP
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            // 处理本地 IPv6 地址
            if ("0:0:0:0:0:0:0:1".equals(ip)) {
                ip = "127.0.0.1";
            }
        }

        // 4. 重要！处理多层代理的情况
        // 如果经过了多个代理服务器，X-Forwarded-For 的值会是多个 IP 逗号分隔的字符串
        // 格式大概是：客户端真实IP, 代理服务器1-IP, 代理服务器2-IP
        // 我们只取第一个，那就是真实的客户端 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }
}