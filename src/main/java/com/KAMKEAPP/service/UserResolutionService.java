package com.KAMKEAPP.service;

import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class UserResolutionService {
    private final UserRepository userRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final SellerRepository sellerRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public UserResolutionService(
            UserRepository userRepository,
            ServiceProviderRepository serviceProviderRepository,
            SellerRepository sellerRepository,
            ManufacturerRepository manufacturerRepository,
            CustomerRepository customerRepository) {
        this.userRepository = userRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.sellerRepository = sellerRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.customerRepository = customerRepository;
    }

    public Optional<User> resolveFromAuthentication(Authentication auth) {
        return resolveFromAuthentication(auth, null);
    }

    public Optional<User> resolveFromAuthentication(Authentication auth, Role preferredRole) {
        if (auth == null || auth.getName() == null || auth.getName().trim().isEmpty()) {
            return Optional.empty();
        }
        Role roleToUse = preferredRole != null ? preferredRole : extractRole(auth);
        return findByPrincipal(auth.getName().trim(), roleToUse);
    }

    public Optional<User> findByPrincipal(String principal, Role preferredRole) {
        if (principal == null || principal.trim().isEmpty()) {
            return Optional.empty();
        }
        String key = principal.trim();

        if (preferredRole != null) {
            Optional<User> byUserAndRole = safeFindByUsernameAndRole(key, preferredRole);
            if (byUserAndRole.isPresent()) {
                return byUserAndRole;
            }
            Optional<User> byMobileAndRole = safeFindByMobileAndRole(key, preferredRole);
            if (byMobileAndRole.isPresent()) {
                return byMobileAndRole;
            }
        }

        List<User> byUsername = userRepository.findAllByUsername(key);
        if (byUsername != null && !byUsername.isEmpty()) {
            return Optional.of(pickBestMatch(byUsername, preferredRole));
        }

        List<User> byMobile = userRepository.findAllByMobileNo(key);
        if (byMobile != null && !byMobile.isEmpty()) {
            return Optional.of(pickBestMatch(byMobile, preferredRole));
        }

        // Fallback for unit-test mocks that only stub findByUsername/findByMobileNo
        Optional<User> fallbackUsername = userRepository.findByUsername(key);
        if (fallbackUsername.isPresent()) {
            return fallbackUsername;
        }
        return userRepository.findByMobileNo(key);
    }

    public Optional<User> resolveByIdOrEntityId(Long id, Role expectedRole) {
        if (id == null) {
            return Optional.empty();
        }
        Optional<User> directUser = userRepository.findById(id);
        if (directUser.isPresent()) {
            User candidate = directUser.get();
            if (expectedRole == null || candidate.getRole() == expectedRole) {
                return directUser;
            }
        }

        if (expectedRole != null) {
            Optional<User> mapped = resolveFromRoleEntity(id, expectedRole);
            if (mapped.isPresent()) {
                return mapped;
            }
            return directUser;
        }

        for (Role roleOrder : new Role[]{Role.SERVICE_PROVIDER, Role.SELLER, Role.MANUFACTURER, Role.CUSTOMER}) {
            Optional<User> mapped = resolveFromRoleEntity(id, roleOrder);
            if (mapped.isPresent()) {
                return mapped;
            }
        }
        return Optional.empty();
    }

    public User resolveForRequest(Authentication auth, Long userIdParam, Role requestedRole, boolean rejectForeignUser) {
        if (auth != null && auth.getName() != null && !auth.getName().trim().isEmpty()) {
            User authenticatedUser = resolveFromAuthentication(auth, requestedRole)
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + auth.getName()));
            boolean isAdmin = isAdmin(auth);

            if (userIdParam == null || userIdParam.equals(authenticatedUser.getId())) {
                return authenticatedUser;
            }
            if (matchesRoleEntityId(authenticatedUser, userIdParam)) {
                return authenticatedUser;
            }
            Optional<User> sameOwnerAccount = resolveByIdOrEntityId(userIdParam, requestedRole)
                    .filter(candidate -> sameAccount(authenticatedUser, candidate.getUsername(), candidate.getMobileNo()));
            if (sameOwnerAccount.isPresent()) {
                return sameOwnerAccount.get();
            }
            if (isAdmin) {
                return resolveByIdOrEntityId(userIdParam, requestedRole)
                        .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userIdParam));
            }
            if (rejectForeignUser) {
                throw new AccessDeniedException("Cannot access another user's partner account.");
            }
            throw new IllegalArgumentException("User id " + userIdParam + " does not match authenticated user.");
        }

        if (userIdParam == null) {
            throw new IllegalArgumentException("Authentication or userId is required.");
        }
        return resolveByIdOrEntityId(userIdParam, requestedRole)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userIdParam));
    }

    public boolean matchesRoleEntityId(User user, Long entityId) {
        if (user == null || user.getRole() == null || entityId == null) {
            return false;
        }
        switch (user.getRole()) {
            case SERVICE_PROVIDER:
                return serviceProviderRepository.findById(entityId)
                        .map(sp -> sameAccount(user, sp.getUsername(), sp.getMobileNo()))
                        .orElse(false);
            case SELLER:
                return sellerRepository.findById(entityId)
                        .map(s -> sameAccount(user, s.getUsername(), s.getMobileNo()))
                        .orElse(false);
            case MANUFACTURER:
                return manufacturerRepository.findById(entityId)
                        .map(m -> sameAccount(user, m.getUsername(), m.getMobileNo()))
                        .orElse(false);
            case CUSTOMER:
                return customerRepository.findById(entityId)
                        .map(c -> sameAccount(user, c.getUsername(), c.getMobileNo()))
                        .orElse(false);
            default:
                return false;
        }
    }

    private Optional<User> resolveFromRoleEntity(Long entityId, Role role) {
        if (entityId == null || role == null) {
            return Optional.empty();
        }
        switch (role) {
            case SERVICE_PROVIDER:
                Optional<ServiceProvider> sp = serviceProviderRepository.findById(entityId);
                if (sp.isPresent()) {
                    return findByUsernameOrMobileAndRole(sp.get().getUsername(), sp.get().getMobileNo(), Role.SERVICE_PROVIDER);
                }
                return Optional.empty();
            case SELLER:
                Optional<Seller> seller = sellerRepository.findById(entityId);
                if (seller.isPresent()) {
                    return findByUsernameOrMobileAndRole(seller.get().getUsername(), seller.get().getMobileNo(), Role.SELLER);
                }
                return Optional.empty();
            case MANUFACTURER:
                Optional<Manufacturer> mfg = manufacturerRepository.findById(entityId);
                if (mfg.isPresent()) {
                    return findByUsernameOrMobileAndRole(mfg.get().getUsername(), mfg.get().getMobileNo(), Role.MANUFACTURER);
                }
                return Optional.empty();
            case CUSTOMER:
                Optional<Customer> customer = customerRepository.findById(entityId);
                if (customer.isPresent()) {
                    return findByUsernameOrMobileAndRole(customer.get().getUsername(), customer.get().getMobileNo(), Role.CUSTOMER);
                }
                return Optional.empty();
            default:
                return Optional.empty();
        }
    }

    private Optional<User> findByUsernameOrMobileAndRole(String username, String mobileNo, Role role) {
        if (username != null && !username.trim().isEmpty()) {
            Optional<User> byUsername = safeFindByUsernameAndRole(username.trim(), role);
            if (byUsername.isPresent()) {
                return byUsername;
            }
        }
        if (mobileNo != null && !mobileNo.trim().isEmpty()) {
            Optional<User> byMobile = safeFindByMobileAndRole(mobileNo.trim(), role);
            if (byMobile.isPresent()) {
                return byMobile;
            }
        }
        return Optional.empty();
    }

    private Optional<User> safeFindByUsernameAndRole(String username, Role role) {
        Optional<User> first = userRepository.findFirstByUsernameAndRoleOrderByIdDesc(username, role);
        if (first.isPresent()) {
            return first;
        }
        return userRepository.findByUsernameAndRole(username, role);
    }

    private Optional<User> safeFindByMobileAndRole(String mobileNo, Role role) {
        Optional<User> first = userRepository.findFirstByMobileNoAndRoleOrderByIdDesc(mobileNo, role);
        if (first.isPresent()) {
            return first;
        }
        return userRepository.findByMobileNoAndRole(mobileNo, role);
    }

    private User pickBestMatch(List<User> candidates, Role preferredRole) {
        if (preferredRole != null) {
            Optional<User> roleMatch = candidates.stream()
                    .filter(u -> u.getRole() == preferredRole)
                    .max(Comparator.comparing(u -> u.getId() != null ? u.getId() : 0L));
            if (roleMatch.isPresent()) {
                return roleMatch.get();
            }
        }
        return candidates.stream()
                .max(Comparator
                        .comparingInt((User u) -> u.getRole() != null && u.getRole() != Role.CUSTOMER ? 1 : 0)
                        .thenComparing(u -> u.getId() != null ? u.getId() : 0L))
                .orElse(candidates.get(0));
    }

    private boolean sameAccount(User user, String entityUsername, String entityMobile) {
        boolean usernameMatch = user.getUsername() != null && entityUsername != null
                && user.getUsername().equalsIgnoreCase(entityUsername.trim());
        boolean mobileMatch = user.getMobileNo() != null && entityMobile != null
                && user.getMobileNo().trim().equals(entityMobile.trim());
        return usernameMatch || mobileMatch;
    }

    public Role extractRole(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) {
            return null;
        }
        for (GrantedAuthority authority : auth.getAuthorities()) {
            if (authority == null || authority.getAuthority() == null) {
                continue;
            }
            String raw = authority.getAuthority().trim();
            if ("ROLE_ANONYMOUS".equalsIgnoreCase(raw) || "ANONYMOUS".equalsIgnoreCase(raw)) {
                continue;
            }
            if (raw.startsWith("ROLE_")) {
                raw = raw.substring(5);
            }
            try {
                return Role.valueOf(raw.toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }

    public boolean isAdmin(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> "ADMIN".equals(a) || "ROLE_ADMIN".equals(a));
    }
}
