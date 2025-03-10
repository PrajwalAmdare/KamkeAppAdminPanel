package com.KAMKEAPP.securityConfig;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfiguration {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf().disable()
				.authorizeHttpRequests(auth -> auth.antMatchers("/api/auth/**", "/api/public/**","/api/admin/**").permitAll()
						//.antMatchers("/api/admin/**").hasAuthority("ADMIN") // Only ADMIN can access /admin
						.antMatchers("/api/customer/**").hasAuthority("CUSTOMER") // Only CUSTOMER can access /customer
						.antMatchers("/api/seller/**").hasAuthority("SELLER") // Only SELLER can access /seller
						.antMatchers("/api/service-provider/**").hasAuthority("SERVICE_PROVIDER") // Only SELLER can
																									// access
																									// /service-provider
						.antMatchers("/api/manufacturer/**").hasAuthority("MANUFACTURER") // Only SELLER can access
																							// /manufacturer
						// Uncomment the line below to disable security (for development or Postman
						// usage.
						//.anyRequest().permitAll()
						/*
						 * .antMatchers("/api/admin/**", "/api/customer/**", "/api/seller/**",
						 * "/api/service-provider/**", "/api/manufacturer/**").permitAll()
						 */
						.anyRequest().authenticated())
				.formLogin(form -> form // Enable default login page
						.permitAll())
				 .logout(logout -> logout
				            .logoutUrl("/logout")  // Default logout URL
				            .invalidateHttpSession(true) // Clear session
				            .clearAuthentication(true) // Remove authentication
				            .deleteCookies("JSESSIONID") // Remove session cookie
				            .permitAll()
				        );

		return http.build();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
			throws Exception {
		return authenticationConfiguration.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(); // Secure password storage
	}

	// Custom Success Handler - Allows only ADMIN to login
	@Bean
	public AuthenticationSuccessHandler adminSuccessHandler() {
		return new AuthenticationSuccessHandler() {
			@Override
			public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
					Authentication authentication) throws IOException, ServletException {
				if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ADMIN"))) {
					response.sendRedirect("/index"); // Allow admin to access
				} else {
					response.sendRedirect("/login?error=not_admin"); // Redirect if not ADMIN
				}
			}
		};
	}
}
