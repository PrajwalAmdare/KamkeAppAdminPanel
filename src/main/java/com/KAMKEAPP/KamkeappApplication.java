/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.boot.CommandLineRunner
 *  org.springframework.boot.SpringApplication
 *  org.springframework.boot.autoconfigure.SpringBootApplication
 *  org.springframework.context.annotation.Bean
 *  org.springframework.scheduling.annotation.EnableScheduling
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.web.servlet.config.annotation.CorsRegistry
 *  org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
 *  org.springframework.web.servlet.config.annotation.WebMvcConfigurer
 */
package com.KAMKEAPP;

import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@EnableScheduling
public class KamkeappApplication extends SpringBootServletInitializer {
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(KamkeappApplication.class);
    }

    @Bean
    public ServletContextInitializer servletContextInitializer() {
        return servletContext -> {
            servletContext.getSessionCookieConfig().setPath("/");
            servletContext.getSessionCookieConfig().setHttpOnly(true);
        };
    }

    public static void main(String[] args) {
        SpringApplication.run(KamkeappApplication.class, (String[]) args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer(final @Value(value = "${file.upload-dir}") String uploadDir) {
        return new WebMvcConfigurer() {

            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**").allowedOrigins(new String[] { "*" })
                        .allowedMethods(new String[] { "GET", "POST", "PUT", "DELETE", "OPTIONS" })
                        .allowedHeaders(new String[] { "*" });
            }

            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String path = Paths.get(uploadDir, new String[0]).toAbsolutePath().normalize().toString().replace("\\",
                        "/");
                if (!path.endsWith("/")) {
                    path = path + "/";
                }
                registry.addResourceHandler(new String[] { "/uploads/**" })
                        .addResourceLocations(new String[] { "file:" + path, "/uploads/" });
            }
        };
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, BrandRepository brandRepository,
            MembershipPlanRepository planRepository, PasswordEncoder passwordEncoder,
            @Value("${admin.mobile-no:}") String adminMobileNo) {
        return args -> {
            try {
                List<String> dummyBrands = Arrays.asList("puma", "adidas", "nike", "reebok");
                for (String dummy : dummyBrands) {
                    List<Brand> brands = brandRepository.findByBrandName(dummy);
                    brandRepository.deleteAll(brands);
                }
                User kamkeAdmin = userRepository.findByUsernameAndRole("Kamke", Role.ADMIN)
                        .orElseGet(() -> userRepository.findByUsernameAndRole("kamke", Role.ADMIN)
                                .orElseGet(() -> userRepository.findByUsernameAndRole("admin", Role.ADMIN)
                                        .orElseGet(() -> {
                                            User u = new User();
                                            u.setRole(Role.ADMIN);
                                            u.setEnabled(true);
                                            u.setMfaEnabled(false);
                                            return u;
                                        })));
                kamkeAdmin.setUsername("Kamke");
                if (kamkeAdmin.getPassword() == null
                        || (!passwordEncoder.matches("Kamke@infosai", kamkeAdmin.getPassword())
                                && !"Kamke@infosai".equals(kamkeAdmin.getPassword()))) {
                    kamkeAdmin.setPassword(passwordEncoder.encode("Kamke@infosai"));
                }
                kamkeAdmin.setRole(Role.ADMIN);
                kamkeAdmin.setEnabled(true);
                if (adminMobileNo != null && !adminMobileNo.trim().isEmpty()
                        && (kamkeAdmin.getMobileNo() == null || kamkeAdmin.getMobileNo().trim().isEmpty())) {
                    kamkeAdmin.setMobileNo(adminMobileNo.trim());
                }
                // Clear only pending/transient challenge fields on startup; preserve enrolled MFA!
                kamkeAdmin.setPendingMfaSecret(null);
                kamkeAdmin.setMfaChallengeHash(null);
                kamkeAdmin.setMfaChallengeExpiresAt(null);
                kamkeAdmin.setMfaChallengeAttempts(0);
                User savedKamkeAdmin = userRepository.save(kamkeAdmin);
                final Long savedId = savedKamkeAdmin.getId();

                userRepository.findByUsernameAndRole("admin", Role.ADMIN).ifPresent(oldAdmin -> {
                    if (!oldAdmin.getId().equals(savedId)) {
                        oldAdmin.setEnabled(false);
                        userRepository.save(oldAdmin);
                    }
                });

                User prajwalAdmin = userRepository.findByUsernameAndRole("prajwal", Role.ADMIN)
                        .orElseGet(() -> userRepository.findByUsernameAndRole("Prajwal", Role.ADMIN).orElse(null));
                if (prajwalAdmin == null) {
                    prajwalAdmin = new User();
                    prajwalAdmin.setRole(Role.ADMIN);
                    prajwalAdmin.setEnabled(true);
                    prajwalAdmin.setMfaEnabled(false);
                }
                prajwalAdmin.setUsername("prajwal");
                if (prajwalAdmin.getPassword() == null
                        || (!passwordEncoder.matches("prajwal", prajwalAdmin.getPassword())
                                && !"prajwal".equals(prajwalAdmin.getPassword()))) {
                    prajwalAdmin.setPassword(passwordEncoder.encode("prajwal"));
                }
                // Clear only pending/transient challenge fields on startup; preserve enrolled MFA!
                prajwalAdmin.setPendingMfaSecret(null);
                prajwalAdmin.setMfaChallengeHash(null);
                prajwalAdmin.setMfaChallengeExpiresAt(null);
                prajwalAdmin.setMfaChallengeAttempts(0);
                userRepository.save(prajwalAdmin);

                MembershipPlan freePlan = planRepository.findFirstByPlanName("Free Membership")
                        .orElseGet(MembershipPlan::new);
                freePlan.setPlanName("Free Membership");
                freePlan.setPlanFor("ALL");
                freePlan.setPrice(0.0);
                freePlan.setDurationInDays(0);
                freePlan.setDescription("Free platform access with no expiry");
                planRepository.save(freePlan);

                MembershipPlan activePlan = planRepository.findFirstByPlanName("Active Membership")
                        .orElseGet(MembershipPlan::new);
                activePlan.setPlanName("Active Membership");
                activePlan.setPlanFor("SERVICE_PROVIDER");
                activePlan.setPrice(150.0);
                activePlan.setDurationInDays(30);
                activePlan.setDescription("Promotional Partner benefits");
                planRepository.save(activePlan);
            } catch (Exception e) {
                System.err.println("Error initializing data: " + e.getMessage());
            }
        };
    }
}
