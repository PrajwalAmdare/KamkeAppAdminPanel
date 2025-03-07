package com.KAMKEAPP.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.ServiceCategory;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ServiceCategoryRepository;
import com.KAMKEAPP.repo.UserRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class UserService implements UserDetailsService {
	
	private final String uploadDirectory = "uploads/";

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MembershipPlanRepository membershipPlanRepository;
    
    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singleton(() -> user.getRole().name()) // Role-based access
        );
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> findByUsernameAndRole(String username, Role role) {
		// TODO Auto-generated method stub
		return userRepository.findByUsernameAndRole(username, role);
	}
    

	public Optional<User> findByUsername(String username) {
		// TODO Auto-generated method stub
		return userRepository.findByUsername(username);
	}

    public User save(User user) {
        return userRepository.save(user);
    }
    
    public List<MembershipPlan> getAllPlans() {
        return membershipPlanRepository.findAll();
    }

    public void savePlan(MembershipPlan plan) {
        membershipPlanRepository.save(plan);
    }

    public void updatePlan(Long id, MembershipPlan updatedPlan) {
        MembershipPlan plan = membershipPlanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        plan.setPlanName(updatedPlan.getPlanName());
        plan.setDescription(updatedPlan.getDescription());
        plan.setPrice(updatedPlan.getPrice());
        plan.setDurationInDays(updatedPlan.getDurationInDays());

        membershipPlanRepository.save(plan);
    }

    public void deletePlan(Long id) {
        membershipPlanRepository.deleteById(id);
    }

    public MembershipPlan getPlanById(Long id) {
        return membershipPlanRepository.findById(id).orElse(null);
    }

    public List<ServiceCategory> getAllCategories() {
        return serviceCategoryRepository.findAll();
    }

    public ServiceCategory saveCategory(String categoryName, MultipartFile imageFile) throws IOException {
        ensureUploadDirectoryExists();

        String imageName = saveFile(imageFile);
        ServiceCategory category = new ServiceCategory();
        category.setCategoryName(categoryName);
        category.setCategoryImage(imageName);

        return serviceCategoryRepository.save(category);
    }

    public ServiceCategory updateCategory(Long id, String categoryName, MultipartFile imageFile) throws IOException {
        Optional<ServiceCategory> optionalCategory = serviceCategoryRepository.findById(id);
        if (optionalCategory.isPresent()) {
            ServiceCategory category = optionalCategory.get();
            category.setCategoryName(categoryName);

            if (imageFile != null && !imageFile.isEmpty()) {
                String imageName = saveFile(imageFile);
                category.setCategoryImage(imageName);
            }

            return serviceCategoryRepository.save(category);
        }
        throw new RuntimeException("Category not found");
    }

    public void deleteCategory(Long id) {
        Optional<ServiceCategory> optionalCategory = serviceCategoryRepository.findById(id);
        if (optionalCategory.isPresent()) {
            String imageName = optionalCategory.get().getCategoryImage();
            deleteFile(imageName);
            serviceCategoryRepository.deleteById(id);
        }
    }

    private void ensureUploadDirectoryExists() {
        File directory = new File(uploadDirectory);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    private String saveFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        Path filePath = Paths.get(uploadDirectory, originalFilename);
        Files.copy(file.getInputStream(), filePath);
        return originalFilename;
    }

    private void deleteFile(String fileName) {
        Path filePath = Paths.get(uploadDirectory, fileName);
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + fileName);
        }
    }


	
}

