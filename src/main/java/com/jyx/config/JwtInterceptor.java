package com.jyx.config;

import com.jyx.healthsys.entity.User;
import com.jyx.utils.UserContext;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtConfig jwtConfig;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 修改这里：从 "Authorization" 改为 "X-token"
        String token = request.getHeader("X-token");
        //System.out.println("Received Token: " + token); // 从请求头获取 Token
        if (token != null) {
            // 如果使用 X-token，通常不需要 Bearer 前缀，所以去掉这行判断
            // token = token.substring(7); // 这行可以注释或删除
            try {
                Claims claims = jwtConfig.parseToken(token);
                Integer userId = claims.get("userId", Integer.class); // 从 Token 提取 userId
                User user = new User();
                user.setId(userId);
                UserContext.setCurrentUser(user); // 存入 ThreadLocal
            } catch (Exception e) {
                // Token 解析失败（过期或无效）
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                return false;
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear(); // 请求结束后清理 ThreadLocal，避免内存泄漏
    }
}