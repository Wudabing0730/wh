package com.wms.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (path.startsWith("/api/system/auth/")) {
            return true;
        }
        String userId = request.getHeader("X-User-Id");
        if (userId == null) {
            response.setStatus(401);
            return false;
        }
        request.setAttribute("currentUserId", userId);
        return true;
    }
}
