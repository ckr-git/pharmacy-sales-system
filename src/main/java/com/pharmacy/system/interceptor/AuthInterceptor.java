package com.pharmacy.system.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.system.annotation.RequireRole;
import com.pharmacy.system.common.JwtUtil;
import com.pharmacy.system.common.Result;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                            Object handler) throws Exception {
        // 放行OPTIONS请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 非Controller方法直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 获取方法或类上的注解
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }

        // 无注解则放行
        if (requireRole == null) {
            return true;
        }

        // 获取Token
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            sendError(response, 401, "请先登录");
            return false;
        }

        // 去除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证Token
        try {
            if (!jwtUtil.validateToken(token)) {
                sendError(response, 401, "登录已过期，请重新登录");
                return false;
            }

            Claims claims = jwtUtil.parseToken(token);
            Integer userRole = (Integer) claims.get("role");
            Long userId = Long.parseLong(claims.get("userId").toString());

            // 检查角色权限
            if (userRole < requireRole.value()) {
                sendError(response, 403, "权限不足");
                return false;
            }

            // 将用户信息存入request
            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentUserRole", userRole);

            return true;
        } catch (Exception e) {
            sendError(response, 401, "Token无效");
            return false;
        }
    }

    private void sendError(HttpServletResponse response, int code, String message)
            throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(code == 401 ? 401 : 403);
        response.getWriter().write(objectMapper.writeValueAsString(
            Result.error(code, message)
        ));
    }
}
