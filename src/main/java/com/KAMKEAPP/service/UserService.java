package com.KAMKEAPP.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.UserRepository;

import java.util.Collections;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MembershipPlanRepository membershipPlanRepository;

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


	
}

