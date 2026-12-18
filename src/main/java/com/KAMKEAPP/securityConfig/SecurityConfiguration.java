/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.Filter
 *  javax.servlet.ServletException
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.security.authentication.AuthenticationManager
 *  org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
 *  org.springframework.security.config.annotation.web.builders.HttpSecurity
 *  org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer$AuthorizedUrl
 *  org.springframework.security.config.annotation.web.configurers.FormLoginConfigurer
 *  org.springframework.security.core.Authentication
 *  org.springframework.security.core.authority.SimpleGrantedAuthority
 *  org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.security.web.SecurityFilterChain
 *  org.springframework.security.web.authentication.AuthenticationSuccessHandler
 *  org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
 *  org.springframework.security.web.util.matcher.AntPathRequestMatcher
 *  org.springframework.security.web.util.matcher.RequestMatcher
 */
package com.KAMKEAPP.securityConfig;

import com.KAMKEAPP.securityConfig.JwtAuthenticationFilter;
import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.FormLoginConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration {
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        org.springframework.security.web.csrf.CookieCsrfTokenRepository csrfTokenRepository =
                org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokenRepository.setCookiePath("/");

        http.csrf()
                .requireCsrfProtectionMatcher(request -> request.getRequestURI().contains("/api/admin/")
                        && request.getHeader("Authorization") == null
                        && !java.util.Arrays.asList("GET", "HEAD", "OPTIONS", "TRACE")
                                .contains(request.getMethod()))
                .csrfTokenRepository(csrfTokenRepository)
                .and()
                .exceptionHandling().authenticationEntryPoint((request, response, exception) -> {
                    if (AppUrlUtil.isApiRequest(request)) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                    } else {
                        response.sendRedirect(AppUrlUtil.resolveRedirectUrl(request, "/login"));
                    }
                })
                .and()
                .authorizeRequests()
                .antMatchers("/", "/login", "/adminLogin", "/api/auth/**",
                        "/api/payment/webhook", "/api/payment/payout-webhook",
                        "/r/**", "/api/referral/validate",
                        "/uploads/**", "/css/**", "/js/**", "/favicon.ico")
                .permitAll()
                .antMatchers(
                        "/api/seller/getSellerProductCategories",
                        "/api/manufacturer/getAllBrands")
                .permitAll()
                .antMatchers(
                        "/api/admin/getAllServiceOrConsultantFor",
                        "/api/admin/getAllServiceOrConsultantForByProfession/**",
                        "/api/admin/getAllBannerImages",
                        "/api/admin/getAllTypeOfProfession",
                        "/api/admin/getSellerType",
                        "/api/admin/getQualification",
                        "/api/admin/getAllMembershipPlansByPlanFor",
                        "/api/admin/getAllMembershipsPlansByPlanFor")
                .permitAll()
                .antMatchers(
                        "/api/admin/getworkIsForbyProviderFor/**",
                        "/api/admin/getWorksForbyProviderFor/**",
                        "/api/admin/getInstallmentWorkbyProviderFor/**",
                        "/api/admin/getInstallationWorkbyProviderFor/**",
                        "/api/admin/getRepairingWorkbyProviderFor/**",
                        "/api/admin/getRepairingWorkByProviderFor/**",
                        "/api/admin/getConsultancybyProviderFor/**",
                        "/api/admin/getConsultancyByProviderFor/**")
                .permitAll()
                        .antMatchers("/api/admin/getMembershipByService/**")
                        .hasAnyAuthority("ADMIN", "ROLE_ADMIN", "SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER")
                        .antMatchers("/api/admin/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN")
                        .antMatchers("/api/seller/getReviewsBySeller/**")
                        .hasAnyAuthority("CUSTOMER", "ROLE_CUSTOMER", "SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER",
                                "SELLER", "ROLE_SELLER", "MANUFACTURER", "ROLE_MANUFACTURER", "ADMIN", "ROLE_ADMIN")
                        .antMatchers("/api/customer/**", "/api/reviews/**")
                .hasAnyAuthority("CUSTOMER", "ROLE_CUSTOMER", "SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER", "SELLER", "ROLE_SELLER", "ADMIN", "ROLE_ADMIN")
                .antMatchers("/api/service-provider/**").hasAnyAuthority("SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER")
                .antMatchers("/api/seller/**").hasAnyAuthority("SELLER", "ROLE_SELLER", "CUSTOMER", "ROLE_CUSTOMER", "MANUFACTURER", "ROLE_MANUFACTURER")
                .antMatchers("/api/manufacturer/**").hasAnyAuthority("MANUFACTURER", "ROLE_MANUFACTURER", "SELLER", "ROLE_SELLER")
                .antMatchers("/api/partner/**", "/api/promo-partner/**")
                .hasAnyAuthority("SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER", "ADMIN", "ROLE_ADMIN",
                        "SELLER", "ROLE_SELLER", "MANUFACTURER", "ROLE_MANUFACTURER")
                .antMatchers("/api/wallet/**", "/api/membership/**")
                .hasAnyAuthority("SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER", "ADMIN", "ROLE_ADMIN",
                        "SELLER", "ROLE_SELLER", "MANUFACTURER", "ROLE_MANUFACTURER")
                .antMatchers("/dashboard", "/index", "/admin/**",
                        "/brand", "/membership", "/pushNotification", "/analytics",
                        "/customerSettings", "/serviceProviderSettings", "/bannerImage",
                        "/listOfServiceProvider", "/listOfSeller", "/listOfManufactuere", "/listOfCustomer",
                        "/verifiedServiceProvider", "/unverifiedServiceProvider",
                        "/verifiedBomfg", "/unverifiedBomfg", "/verifiedSellers", "/unverifiedSellers",
                        "/otherMasterSetting", "/quoteRequestForm",
                        "/partnerOverview", "/partnerCodeReport", "/partnerServices",
                        "/partnerNotifications", "/partnerRevenue", "/partnerWithdrawalsSettings",
                        "/partnerWithdrawals", "/partnerSettings")
                .hasAnyAuthority("ADMIN", "ROLE_ADMIN")
                .antMatchers("/api/**").authenticated()
                .anyRequest().authenticated()
                .and()
                .formLogin().disable()
                .logout().logoutRequestMatcher(new AntPathRequestMatcher("/logout")).logoutSuccessUrl("/login")
                .invalidateHttpSession(true).clearAuthentication(true).deleteCookies("JSESSIONID", "jwtToken").permitAll()
                .and()
                .addFilterBefore((Filter) this.jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return (SecurityFilterChain) http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler adminSuccessHandler() {
        return new AuthenticationSuccessHandler() {

            public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                    Authentication authentication) throws IOException, ServletException {
                if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ADMIN"))) {
                    response.sendRedirect(AppUrlUtil.resolveRedirectUrl(request, "/"));
                } else {
                    response.sendRedirect(AppUrlUtil.resolveRedirectUrl(request, "/login?error=not_admin"));
                }
            }
        };
    }
}
