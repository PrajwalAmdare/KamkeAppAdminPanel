package com.KAMKEAPP.securityConfig;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.UserRepository;
import java.io.IOException;
import java.util.Optional;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class AdminMfaWebConfiguration implements WebMvcConfigurer {
    private static final String[] ADMIN_PAGES = {
        "/brand", "/index", "/dashboard", "/membership", "/pushNotification", "/analytics",
        "/customerSettings", "/serviceProviderSettings", "/bannerImage",
        "/listOfServiceProvider", "/listOfSeller", "/listOfManufactuere",
        "/listOfCustomer", "/verifiedServiceProvider", "/unverifiedServiceProvider",
        "/verifiedBomfg", "/unverifiedBomfg", "/verifiedSellers", "/unverifiedSellers",
        "/otherMasterSetting", "/quoteRequestForm"
    };

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public AdminMfaWebConfiguration(UserRepository userRepository, ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminSessionInterceptor(userRepository, objectMapper))
                .addPathPatterns("/api/admin/**")
                .excludePathPatterns(
                        "/api/admin/getAllServiceOrConsultantFor",
                        "/api/admin/getAllServiceOrConsultantForByProfession/**",
                        "/api/admin/getAllBannerImages",
                        "/api/admin/getAllTypeOfProfession",
                        "/api/admin/getSellerType",
                        "/api/admin/getQualification",
                        "/api/admin/getAllMembershipPlansByPlanFor",
                        "/api/admin/getworkIsForbyProviderFor/**",
                        "/api/admin/getInstallmentWorkbyProviderFor/**",
                        "/api/admin/getRepairingWorkbyProviderFor/**",
                        "/api/admin/getConsultancybyProviderFor/**")
                .addPathPatterns(ADMIN_PAGES);
    }

    private static final class AdminSessionInterceptor implements HandlerInterceptor {
        private final UserRepository userRepository;
        private final ObjectMapper objectMapper;

        private AdminSessionInterceptor(UserRepository userRepository, ObjectMapper objectMapper) {
            this.userRepository = userRepository;
            this.objectMapper = objectMapper;
        }

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                throws IOException {
            HttpSession session = request.getSession(false);
            Object userId = session == null ? null : session.getAttribute("adminUserId");
            boolean authenticated = session != null
                    && Boolean.TRUE.equals(session.getAttribute("adminMfaAuthenticated"))
                    && userId instanceof Long;
            if (authenticated) {
                Optional<User> user = userRepository.findById((Long) userId);
                authenticated = user.isPresent()
                        && user.get().isEnabled()
                        && user.get().isMfaEnabled()
                        && user.get().getRole() == Role.ADMIN;
            }
            if (authenticated) {
                return true;
            }

            if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getWriter(),
                        new ApiResponse("error", "Admin MFA login is required.", null));
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return false;
        }
    }
}
