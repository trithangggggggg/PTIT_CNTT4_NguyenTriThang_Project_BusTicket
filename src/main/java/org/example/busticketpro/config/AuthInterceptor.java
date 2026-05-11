package org.example.busticketpro.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);

        String role = null;
        if (session != null) {
            role = (String) session.getAttribute("currentRole");
        }

        // Chưa đăng nhập mà vào các khu vực cần login
        if (role == null &&
                (uri.startsWith("/admin")
                        || uri.startsWith("/staff")
                        || uri.startsWith("/booking")
                        || uri.startsWith("/passenger")
                        || uri.startsWith("/profile"))) {
            response.sendRedirect("/auth/login");
            return false;
        }

        // Chỉ ADMIN được vào /admin/**
        if (uri.startsWith("/admin")) {
            if (!"ADMIN".equals(role)) {
                response.sendRedirect("/");
                return false;
            }
        }

        // Chỉ STAFF được vào /staff/**
        if (uri.startsWith("/staff")) {
            if (!"STAFF".equals(role)) {
                response.sendRedirect("/");
                return false;
            }
        }

        // Chỉ PASSENGER được vào /booking/**
        if (uri.startsWith("/booking")) {
            if (!"PASSENGER".equals(role)) {
                response.sendRedirect("/");
                return false;
            }
        }

        // Chỉ PASSENGER được vào /passenger/**
        if (uri.startsWith("/passenger")) {
            if (!"PASSENGER".equals(role)) {
                response.sendRedirect("/");
                return false;
            }
        }

        // /profile thì user nào đăng nhập rồi cũng được vào
        if (uri.startsWith("/profile")) {
            if (role == null) {
                response.sendRedirect("/auth/login");
                return false;
            }
        }

        return true;
    }
}