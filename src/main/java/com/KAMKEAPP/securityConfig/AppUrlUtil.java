package com.KAMKEAPP.securityConfig;

import javax.servlet.http.HttpServletRequest;

public class AppUrlUtil {

    public static String resolveRedirectUrl(HttpServletRequest request, String path) {
        String cleanPath = path.startsWith("/") ? path : ("/" + path);
        String host = request.getHeader("X-Forwarded-Host");
        if (host == null) {
            host = request.getHeader("Host");
        }
        // When proxied for admin.kamke.in where public root is /
        if (host != null && host.contains("admin.kamke.in")) {
            String uri = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && !"/".equals(contextPath)
                    && uri != null && uri.startsWith(contextPath)) {
                return contextPath + cleanPath;
            }
            return cleanPath;
        }
        String contextPath = request.getContextPath();
        if (contextPath == null || contextPath.isEmpty() || "/".equals(contextPath)) {
            return cleanPath;
        }
        return contextPath + cleanPath;
    }

    public static boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        return uri.startsWith("/api/")
                || (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath + "/api/"));
    }
}

