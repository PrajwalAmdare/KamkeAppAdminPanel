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
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@EnableScheduling
public class KamkeappApplication {
    public static void main(String[] args) {
        SpringApplication.run(KamkeappApplication.class, (String[])args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer(final @Value(value="${file.upload-dir}") String uploadDir) {
        return new WebMvcConfigurer(){

            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**").allowedOrigins(new String[]{"*"}).allowedMethods(new String[]{"GET", "POST", "PUT", "DELETE", "OPTIONS"}).allowedHeaders(new String[]{"*"});
            }

            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String path = Paths.get(uploadDir, new String[0]).toAbsolutePath().normalize().toString().replace("\\", "/");
                if (!path.endsWith("/")) {
                    path = path + "/";
                }
                registry.addResourceHandler(new String[]{"/uploads/**"}).addResourceLocations(new String[]{"file:" + path});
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
<<<<<<< HEAD
                User admin = userRepository.findByUsernameAndRole("admin", Role.ADMIN).orElse(null);
                if (admin == null) {
                    admin = new User();
                    admin.setUsername("admin");
                    admin.setPassword(passwordEncoder.encode((CharSequence)"admin"));
                    admin.setRole(Role.ADMIN);
                    admin.setEnabled(true);
                }
                if (adminMobileNo != null && !adminMobileNo.trim().isEmpty()) {
                    admin.setMobileNo(adminMobileNo.trim());
                }
                if (admin.getId() == null || (adminMobileNo != null && !adminMobileNo.trim().isEmpty())) {
                    userRepository.save(admin);
=======
                if (!userRepository.findByUsername("admin").isPresent()) {
                    String initialAdminPassword = System.getenv("ADMIN_INITIAL_PASSWORD");
                    if (initialAdminPassword == null || initialAdminPassword.trim().isEmpty()) {
                        System.err.println("ADMIN_INITIAL_PASSWORD is not set; the default admin account was not created.");
                    } else {
                        User admin = new User();
                        admin.setUsername("admin");
                        admin.setPassword(passwordEncoder.encode(initialAdminPassword));
                        admin.setRole(Role.ADMIN);
                        admin.setEnabled(true);
                        userRepository.save(admin);
                    }
>>>>>>> 9b1c4c9600879a30b8fe5d1fa204f9d1d85b5257
                }
                List<MembershipPlan> existingPlans = planRepository.findAll();
                List<String> validPlans = Arrays.asList("Free Membership", "Active Membership");
                for (MembershipPlan plan : existingPlans) {
                    if (validPlans.contains(plan.getPlanName())) continue;
                    try {
                        planRepository.delete(plan);
                        planRepository.flush();
                    }
                    catch (Exception e) {
                        System.err.println("Could not delete plan " + plan.getPlanName() + " due to foreign key constraints.");
                    }
                }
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
            }
            catch (Exception e) {
                System.err.println("Error initializing data: " + e.getMessage());
            }
        };
    }
}
