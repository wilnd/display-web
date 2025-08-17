package com.linkwall.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class PortFilter extends OncePerRequestFilter {

    @Value("${server.port:8084}")
    private int portalPort;

    @Value("${app.admin-port:8085}")
    private int adminPort;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        int localPort = request.getLocalPort();
        String requestURI = request.getRequestURI();

        // 首页请求做 redirect
        if ("/".equals(requestURI)) {
            if (localPort == portalPort) {
                response.sendRedirect(request.getContextPath() + "/portal/index.html");
                return;
            } else if (localPort == adminPort) {
                response.sendRedirect(request.getContextPath() + "/admin/index.html");
                return;
            }
        }

        // Portal 端口禁止访问 Admin API
        if (localPort == portalPort && requestURI.startsWith("/api/admin/")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // Admin 端口禁止访问 Portal API
        if (localPort == adminPort && requestURI.startsWith("/api/sites/")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // 交给后续过滤器/控制器处理
        filterChain.doFilter(request, response);
    }
}
