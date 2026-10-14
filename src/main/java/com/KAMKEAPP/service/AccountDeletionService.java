// ============================================================
// File 1: com/KAMKEAPP/service/AccountDeletionService.java
// Names marked ADAPT are guesses. Match them to your repos/services.
// ============================================================
package com.KAMKEAPP.service;

import com.KAMKEAPP.model.*;
import com.KAMKEAPP.repo.*;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountDeletionService {

    @Autowired private CustomerService customerService;
    @Autowired private ManufacturerService manufacturerService;
    @Autowired private SellerService sellerService;
    @Autowired private ServiceProviderService serviceProviderService;
    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private UserMembershipRepository userMembershipRepository;
    @Autowired private WithdrawalRequestRepository withdrawalRequestRepository;
    @Autowired private SellerAnalyticsEventRepository sellerAnalyticsEventRepository;
    @Autowired private ServiceProviderAnalyticsRepo serviceProviderAnalyticsEventRepository;
    @Autowired private SellerProductRepository sellerProductRepository;
    @Autowired private ProductInfoTemplateRepository productInfoTemplateRepository;
    @Autowired private BookingRepo bookingRepository;
    @Autowired private QuoteRequestRepository quoteRequestRepository;
    @Autowired private ServiceRepository serviceRepository;

    // rollbackFor = Exception.class: any failure rolls back everything.
    // No try/catch here on purpose. Let exceptions escape.

    @Transactional(rollbackFor = Exception.class)
    public void deleteProvider(Long id) {
        ServiceProvider provider = serviceProviderService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Provider not found"));
        User user = userRepository.findByUsernameAndRole(provider.getUsername(), Role.SERVICE_PROVIDER)
                .orElse(null);
        guardMoney(user);

        serviceProviderAnalyticsEventRepository.deleteByServiceProviderId(id);
        bookingRepository.deleteByProviderId(id);
        quoteRequestRepository.deleteByServiceProviderId(id);
        serviceRepository.deleteByServiceProviderId(id);
        deleteUserDependents(user);
        serviceProviderService.deleteServiceProvider(id);
        userService.deleteByUsernameAndRole(provider.getUsername(), Role.SERVICE_PROVIDER);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSeller(Long id) {
        Seller seller = sellerService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Seller not found"));
        User user = userRepository.findByUsernameAndRole(seller.getUsername(), Role.SELLER).orElse(null);
        guardMoney(user);

        sellerAnalyticsEventRepository.deleteBySellerId(id);
        sellerAnalyticsEventRepository.deleteByProductSellerId(id);
        sellerProductRepository.deleteBySellerId(id);
        deleteUserDependents(user);
        sellerService.deleteSeller(id);
        userService.deleteByUsernameAndRole(seller.getUsername(), Role.SELLER);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteManufacturer(Long id) {
        Manufacturer mfg = manufacturerService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Manufacturer not found"));
        User user = userRepository.findByUsernameAndRole(mfg.getUsername(), Role.MANUFACTURER).orElse(null);
        guardMoney(user);

        productInfoTemplateRepository.deleteByUsername(mfg.getUsername());
        deleteUserDependents(user);
        manufacturerService.deleteManufacturer(id);
        userService.deleteByUsernameAndRole(mfg.getUsername(), Role.MANUFACTURER);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Long id) {
        Customer customer = customerService.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Customer not found"));
        User user = userRepository.findByUsernameAndRole(customer.getUsername(), Role.CUSTOMER).orElse(null);

        bookingRepository.deleteByCustomerId(id);
        quoteRequestRepository.deleteByCustomerId(id);
        deleteUserDependents(user);
        customerService.deleteCustomer(id);
        userService.deleteByUsernameAndRole(customer.getUsername(), Role.CUSTOMER);
    }

    /** Used by self-service delete: resolves the role record from the logged-in user. */
    @Transactional(rollbackFor = Exception.class)
    public void deleteByUser(User user) {
        if (user == null) {
            throw new NoSuchElementException("User not found");
        }
        switch (user.getRole()) {
            case SERVICE_PROVIDER: {
                ServiceProvider p = serviceProviderService.findByUsername(user.getUsername())
                        .orElseThrow(() -> new NoSuchElementException("Provider not found"));
                deleteProvider(p.getId());
                break;
            }
            case SELLER: {
                Seller s = sellerService.findByUsername(user.getUsername())
                        .orElseThrow(() -> new NoSuchElementException("Seller not found"));
                deleteSeller(s.getId());
                break;
            }
            case MANUFACTURER: {
                Manufacturer m = manufacturerService.findByUsername(user.getUsername())
                        .orElseThrow(() -> new NoSuchElementException("Manufacturer not found"));
                deleteManufacturer(m.getId());
                break;
            }
            case CUSTOMER: {
                Customer c = customerService.findByUsername(user.getUsername())
                        .orElseThrow(() -> new NoSuchElementException("Customer not found"));
                deleteCustomer(c.getId());
                break;
            }
            default:
                throw new IllegalStateException("This account type cannot be deleted here.");
        }
    }

    /** Block deletion while money is owed or in flight. Keeps your payout trail intact. */
    private void guardMoney(User user) {
        if (user == null) return;
        boolean pendingWithdrawal = withdrawalRequestRepository.findAll().stream()
                .anyMatch(w -> user.getId().equals(w.getUserId())
                        && (w.getStatus() == WithdrawalStatus.PENDING
                            || w.getStatus() == WithdrawalStatus.APPROVED));
        if (pendingWithdrawal) {
            throw new IllegalStateException("A withdrawal is pending. Wait until it completes before deleting.");
        }
    }

    /** Remove rows that point at the user and would cause FK errors or orphans. */
    private void deleteUserDependents(User user) {
        if (user == null) return;
        userMembershipRepository.deleteByUserId(user.getId());
    }
}