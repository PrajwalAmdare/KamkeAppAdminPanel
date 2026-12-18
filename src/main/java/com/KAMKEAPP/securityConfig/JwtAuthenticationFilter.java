/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.FilterChain
 *  javax.servlet.ServletException
 *  javax.servlet.ServletRequest
 *  javax.servlet.ServletResponse
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.security.authentication.UsernamePasswordAuthenticationToken
 *  org.springframework.security.core.Authentication
 *  org.springframework.security.core.context.SecurityContextHolder
 *  org.springframework.security.core.userdetails.UserDetails
 *  org.springframework.security.web.authentication.WebAuthenticationDetailsSource
 *  org.springframework.stereotype.Component
 *  org.springframework.web.filter.OncePerRequestFilter
 */
package com.KAMKEAPP.securityConfig;

import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.UserService;
import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpSession;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import com.KAMKEAPP.model.Role;

@Component
public class JwtAuthenticationFilter
extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserService userDetailsService;

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        UserDetails userDetails;
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        } else if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwtToken".equals(cookie.getName()) || "token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }
        if (token != null && !token.trim().isEmpty()) {
            try {
                username = this.jwtUtil.extractUsername(token);
            } catch (Exception ignored) {
            }
        }
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Long tokenUserId = null;
                String tokenRole = null;
                try {
                    tokenUserId = this.jwtUtil.extractUserId(token);
                    tokenRole = this.jwtUtil.extractRole(token);
                } catch (Exception ignored) {
                }

                userDetails = null;
                if (tokenUserId != null) {
                    userDetails = this.userDetailsService.loadUserById(tokenUserId);
                }
                if (userDetails == null && tokenRole != null) {
                    try {
                        userDetails = this.userDetailsService.loadUserByUsernameAndRole(username, Role.valueOf(tokenRole));
                    } catch (Exception ignored) {
                    }
                }
                if (userDetails == null) {
                    userDetails = this.userDetailsService.loadUserByUsername(username);
                }
                if (this.jwtUtil.validateToken(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication((Authentication)authToken);

                    boolean isAdmin = userDetails.getAuthorities().stream()
                            .anyMatch(a -> "ADMIN".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()));
                    if (isAdmin) {
                        HttpSession session = request.getSession(true);
                        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, authToken);
                        session.setAttribute("adminMfaAuthenticated", Boolean.TRUE);
                        if (session.getAttribute("adminUserId") == null) {
                            this.userDetailsService.findByUsernameAndRole(username, Role.ADMIN)
                                    .ifPresent(u -> session.setAttribute("adminUserId", u.getId()));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        chain.doFilter((ServletRequest)request, (ServletResponse)response);
    }
}


