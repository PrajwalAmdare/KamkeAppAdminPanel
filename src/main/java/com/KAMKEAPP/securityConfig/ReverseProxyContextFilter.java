package com.KAMKEAPP.securityConfig;

import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Handles reverse-proxy edge cases (e.g. Nginx mapping root domain to /KAMKEAPP/)
 * where requests sent with /KAMKEAPP/ would otherwise cause double-context paths
 * and infinite redirect loops.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ReverseProxyContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String servletPath = request.getServletPath();
        if (servletPath != null && (servletPath.equals("/KAMKEAPP") || servletPath.startsWith("/KAMKEAPP/"))) {
            String stripped = servletPath.substring("/KAMKEAPP".length());
            if (stripped.isEmpty()) {
                stripped = "/";
            }
            if ("GET".equalsIgnoreCase(request.getMethod()) || "HEAD".equalsIgnoreCase(request.getMethod())) {
                String queryString = request.getQueryString();
                String target = stripped + (queryString != null && !queryString.isEmpty() ? ("?" + queryString) : "");
                response.sendRedirect(target);
                return;
            } else {
                request.getRequestDispatcher(stripped).forward(request, response);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}

