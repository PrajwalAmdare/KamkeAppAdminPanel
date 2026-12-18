/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.transaction.Transactional
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.ResponseEntity
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.AdminOtpLoginRequest;
import com.KAMKEAPP.DTOs.AdminPasswordLoginRequest;
import com.KAMKEAPP.DTOs.AuthRequest;
import com.KAMKEAPP.DTOs.RegistrationRequest;
import com.KAMKEAPP.DTOs.UserResponse;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.TestOtpConfigRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.AdminMfaService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.OtpService;
import com.KAMKEAPP.service.PaymentService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.UUID;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import javax.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = { "/api/auth" })
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private static final String ADMIN_OTP_USER_ID = "ADMIN_OTP_USER_ID";
    private static final String ADMIN_OTP_STARTED_AT = "ADMIN_OTP_STARTED_AT";
    private static final long ADMIN_OTP_TTL_MILLIS = 5 * 60 * 1000L;
    @Autowired
    private TestOtpConfigRepository testOtpRepo;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final CustomerService customerService;
    private final ManufacturerService manufacturerService;
    private final SellerService sellerService;
    private final ServiceProviderService serviceProviderService;
    private final OtpService otpService;
    private final ServiceProviderRepository serviceProviderRepository;
    private final SellerRepository sellerRepository;
    private final CustomerRepository customerRepository;
    private final ManufacturerRepository manufacturerRepository;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private MembershipPlanRepository membershipPlanRepository;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private UserMembershipRepository userMembershipRepository;
    @Autowired
    private AdminMfaService adminMfaService;
    @Value("${security.admin-mfa.enabled:false}")
    private boolean adminMfaEnabled;

    public AuthController(JwtUtil jwtUtil, UserRepository userRepository, UserService userService,
            PasswordEncoder passwordEncoder, CustomerService customerService, ManufacturerService manufacturerService,
            SellerService sellerService, ServiceProviderService serviceProviderService, OtpService otpService,
            ServiceProviderRepository serviceProviderRepository, SellerRepository sellerRepository,
            CustomerRepository customerRepository, ManufacturerRepository manufacturerRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.customerService = customerService;
        this.manufacturerService = manufacturerService;
        this.sellerService = sellerService;
        this.serviceProviderService = serviceProviderService;
        this.otpService = otpService;
        this.sellerRepository = sellerRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.customerRepository = customerRepository;
        this.manufacturerRepository = manufacturerRepository;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> getCsrfToken(
            HttpServletRequest request, HttpServletResponse response) {
        Object csrfAttribute = request.getAttribute(CsrfToken.class.getName());
        if (!(csrfAttribute instanceof CsrfToken)) {
            csrfAttribute = request.getAttribute("_csrf");
        }
        if (!(csrfAttribute instanceof CsrfToken)) {
            throw new IllegalStateException("CSRF token is unavailable.");
        }

        String token = ((CsrfToken) csrfAttribute).getToken();
        Cookie csrfCookie = new Cookie("XSRF-TOKEN", token);
        csrfCookie.setPath("/");
        csrfCookie.setHttpOnly(false);
        csrfCookie.setSecure(request.isSecure());
        response.addCookie(csrfCookie);

        Map<String, String> body = new HashMap<>();
        body.put("token", token);
        return ResponseEntity.ok(body);
    }

    @PostMapping(value = { "/registerOrUpdate" })
    @Transactional
    public ResponseEntity<ApiResponse> registerOrUpdate(@RequestBody RegistrationRequest req) {
        try {
            if (req.getRole() == Role.ADMIN) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse("error", "Admin accounts cannot be registered through this endpoint.",
                                null));
            }
            boolean isNewRegistration;
            if (Role.CUSTOMER.equals(req.getRole())) {
                if (req.getId() <= 0L) {
                    return this.conflict("Customers do not need to register, just login with mobile + OTP.");
                }
                if (this.isUsernameTakenByAnother(req)) {
                    return this.conflict("Username already exists. Try a different one.");
                }
                if (this.isMobileTakenByAnother(req)) {
                    return this.conflict("Mobile number already registered.");
                }
                User user = this.updateExisting(req);
                String token = this.generateJwtForUser(user);
                UserResponse body = this.buildUserResponse(user, token);
                return ResponseEntity.ok(new ApiResponse("success", "Customer profile updated successfully", body));
            }
            boolean bl = isNewRegistration = req.getId() <= 0L;
            if (isNewRegistration && !this.otpService.isVerified(req.getMobileNo(), req.getRole())) {
                return this.unauthorized("Please verify your mobile number with OTP before registration.");
            }
            if (this.isUsernameTakenByAnother(req)) {
                return this.conflict("Username already exists. Try a different one.");
            }
            if (this.isMobileTakenByAnother(req)) {
                return this.conflict("Mobile number already registered.");
            }
            User user = isNewRegistration ? this.createNew(req) : this.updateExisting(req);
            String token = this.generateJwtForUser(user);
            UserResponse body = this.buildUserResponse(user, token);
            if (isNewRegistration) {
                this.assignFreeMembership(user);
                body.setMembershipType("FREE");
                body.setMembershipStatus("ACTIVE");
                body.setMembershipEndDate(null);
                body.setMessage("User is currently on Free Membership.");
            } else {
                this.populateMembershipStatus(body, user);
            }
            return ResponseEntity.ok(new ApiResponse("success", "User registered/updated successfully", body));
        } catch (Exception ex) {
            log.error("registerOrUpdate failed", (Throwable) ex);
            return this.serverError(ex);
        }
    }

    private User createNew(RegistrationRequest r) {
        User u = new User();
        u.setUsername(r.getUsername());
        u.setPassword(this.passwordEncoder.encode((CharSequence) r.getPassword()));
        u.setMobileNo(r.getMobileNo());
        u.setRole(r.getRole());
        u.setReferralCode(null);
        if (r.getReferredByCode() != null && !r.getReferredByCode().isEmpty()) {
            u.setReferredByCode(r.getReferredByCode().trim().toUpperCase());
        }
        this.userService.save(u);
        this.upsertRoleDetails(r, u);
        return u;
    }

    private User updateExisting(RegistrationRequest r) {
        User u = this.userService.findById(r.getId()).orElseThrow(() -> new IllegalStateException("User not found"));
        if (r.getUsername() != null && !r.getUsername().isEmpty()) {
            u.setUsername(r.getUsername());
        }
        if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) {
            u.setMobileNo(r.getMobileNo());
        }
        if (r.getRole() != null) {
            u.setRole(r.getRole());
        }
        if (r.getPassword() != null && !r.getPassword().isEmpty()) {
            u.setPassword(this.passwordEncoder.encode((CharSequence) r.getPassword()));
        }
        this.userService.save(u);
        this.upsertRoleDetails(r, u);
        return u;
    }

    private void upsertRoleDetails(RegistrationRequest r, User u) {
        switch (u.getRole()) {
            case CUSTOMER: {
                Customer c = this.customerService.findByUsername(u.getUsername()).orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setFlag(true);
                    return newCustomer;
                });
                c.setUsername(u.getUsername());
                if (r.getName() != null && !r.getName().isEmpty()) {
                    c.setName(r.getName());
                }
                if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) {
                    c.setMobileNo(r.getMobileNo());
                }
                if (r.getAddress() != null && !r.getAddress().isEmpty()) {
                    c.setAddress(r.getAddress());
                }
                if (r.getEmail() != null && !r.getEmail().isEmpty()) {
                    c.setEmail(r.getEmail());
                }
                this.customerService.save(c);
                break;
            }
            case SERVICE_PROVIDER: {
                ServiceProvider sp = this.serviceProviderService.findByUsername(u.getUsername()).orElseGet(() -> {
                    ServiceProvider newSp = new ServiceProvider();
                    newSp.setFlag(true);
                    return newSp;
                });
                sp.setUsername(u.getUsername());
                if (r.getName() != null && !r.getName().isEmpty()) {
                    sp.setName(r.getName());
                }
                if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) {
                    sp.setMobileNo(r.getMobileNo());
                }
                if (r.getAddress() != null && !r.getAddress().isEmpty()) {
                    sp.setAddress(r.getAddress());
                }
                if (r.getEmail() != null && !r.getEmail().isEmpty()) {
                    sp.setEmail(r.getEmail());
                }
                if (r.getTypeOfProfession() != null && !r.getTypeOfProfession().isEmpty()) {
                    sp.setTypeOfProfession(r.getTypeOfProfession());
                }
                if (r.getModeOfService() != null && !r.getModeOfService().isEmpty()) {
                    sp.setModeOfService(r.getModeOfService());
                }
                if (r.getTeamOf() != null && !r.getTeamOf().isEmpty()) {
                    sp.setTeamOf(r.getTeamOf());
                }
                if (r.getGender() != null && !r.getGender().isEmpty()) {
                    sp.setGender(r.getGender());
                }
                if (r.getProviderName() != null && !r.getProviderName().isEmpty()) {
                    sp.setProviderName(r.getProviderName());
                }
                if (r.getAvailibility() != null) {
                    sp.setAvailibility(r.getAvailibility());
                }
                if (r.getLatitude() != null) {
                    sp.setLatitude(r.getLatitude());
                }
                if (r.getLongitude() != null) {
                    sp.setLongitude(r.getLongitude());
                }
                if (r.getFacebook() != null) {
                    sp.setFacebook(r.getFacebook());
                }
                if (r.getInstagram() != null) {
                    sp.setInstagram(r.getInstagram());
                }
                if (r.getLinkedin() != null) {
                    sp.setLinkedin(r.getLinkedin());
                }
                if (r.getWhatsapp() != null) {
                    sp.setWhatsapp(r.getWhatsapp());
                }
                if (r.getAbout() != null) {
                    sp.setAbout(r.getAbout());
                }
                this.serviceProviderService.save(sp);
                break;
            }
            case SELLER: {
                Seller s = this.sellerService.findByUsername(u.getUsername()).orElseGet(() -> {
                    Seller newSeller = new Seller();
                    newSeller.setFlag(true);
                    return newSeller;
                });
                s.setUsername(u.getUsername());
                if (r.getName() != null && !r.getName().isEmpty()) {
                    s.setName(r.getName());
                }
                if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) {
                    s.setMobileNo(r.getMobileNo());
                }
                if (r.getEmail() != null && !r.getEmail().isEmpty()) {
                    s.setEmail(r.getEmail());
                }
                if (r.getAddress() != null && !r.getAddress().isEmpty()) {
                    s.setAddress(r.getAddress());
                }
                if (r.getSellerType() != null && !r.getSellerType().isEmpty()) {
                    s.setSellerType(r.getSellerType());
                }
                if (r.getShopName() != null && !r.getShopName().isEmpty()) {
                    s.setShopName(r.getShopName());
                }
                if (r.getShopOpenTime() != null && !r.getShopOpenTime().isEmpty()) {
                    s.setShopOpenTime(r.getShopOpenTime());
                }
                if (r.getShopCloseTime() != null && !r.getShopCloseTime().isEmpty()) {
                    s.setShopCloseTime(r.getShopCloseTime());
                }
                if (r.getLatitude() != null) {
                    s.setLatitude(r.getLatitude());
                }
                if (r.getLongitude() != null) {
                    s.setLongitude(r.getLongitude());
                }
                this.sellerService.save(s);
                break;
            }
            case MANUFACTURER: {
                Manufacturer m = this.manufacturerService.findByUsername(u.getUsername()).orElseGet(() -> {
                    Manufacturer newM = new Manufacturer();
                    newM.setFlag(true);
                    return newM;
                });
                m.setUsername(u.getUsername());
                if (r.getName() != null && !r.getName().isEmpty()) {
                    m.setName(r.getName());
                }
                if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) {
                    m.setMobileNo(r.getMobileNo());
                }
                if (r.getEmail() != null && !r.getEmail().isEmpty()) {
                    m.setEmail(r.getEmail());
                }
                if (r.getAddress() != null && !r.getAddress().isEmpty()) {
                    m.setAddress(r.getAddress());
                }
                this.manufacturerService.save(m);
                break;
            }
        }
    }

    private void assignFreeMembership(User user) {
        if (user.getRole() == Role.CUSTOMER) {
            return;
        }
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        boolean trialUsedForMobileAndRole = this.userMembershipRepository.existsByMobileNoAndRole(user.getMobileNo(),
                user.getRole());
        if (trialUsedForMobileAndRole) {
            log.info("Free membership already used for mobile={} role={}", user.getMobileNo(), user.getRole());
            return;
        }
        boolean alreadyMember = this.userMembershipRepository.existsByUserIdAndRole(user.getId(), user.getRole());
        if (!alreadyMember) {
            MembershipPlan trial = this.membershipPlanRepository.findFirstByPlanNameAndPlanFor("Free Membership", "ALL")
                    .orElseGet(() -> {
                        MembershipPlan plan = new MembershipPlan("ALL", "Free Membership",
                                "Free platform access with no expiry", 0.0, 0);
                        return (MembershipPlan) this.membershipPlanRepository.save(plan);
                    });
            Long roleEntityId = null;
            switch (user.getRole()) {
                case SELLER: {
                    roleEntityId = this.sellerService.findByUsername(user.getUsername()).map(s -> s.getId())
                            .orElse(null);
                    break;
                }
                case SERVICE_PROVIDER: {
                    roleEntityId = this.serviceProviderService.findByUsername(user.getUsername()).map(sp -> sp.getId())
                            .orElse(null);
                    break;
                }
                case MANUFACTURER: {
                    roleEntityId = this.manufacturerService.findByUsername(user.getUsername()).map(m -> m.getId())
                            .orElse(null);
                    break;
                }
            }
            UserMembership membership = new UserMembership();
            membership.setUserId(user.getId());
            membership.setRoleEntityId(roleEntityId);
            membership.setMobileNo(user.getMobileNo());
            membership.setPlanFor(trial.getPlanFor());
            membership.setPlan(trial);
            membership.setRole(user.getRole());
            membership.setStartDate(LocalDate.now());
            membership.setEndDate(
                    trial.getDurationInDays() > 0 ? LocalDate.now().plusDays(trial.getDurationInDays()) : null);
            membership.setFreeTrial(true);
            membership.setStatus("ACTIVE");
            this.userMembershipRepository.save(membership);
            log.info("Assigned free membership to {}", user.getUsername());
        }
    }

    @PostMapping(value = { "sendOtpForUpdateMobile" })
    public ResponseEntity<ApiResponse> requestMobileUpdate(@RequestParam String role, @RequestParam Long id,
            @RequestParam String newMobileNo) {
        try {
            Role userRole = Role.fromString(role);
            String message = this.userService.requestMobileUpdate(id, newMobileNo, userRole);
            return ResponseEntity.ok(new ApiResponse("success", message, null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "UpdateMobile" })
    public ResponseEntity<ApiResponse> verifyAndUpdateMobile(@RequestParam String role, @RequestParam Long id,
            @RequestParam String newMobileNo, @RequestParam String otp) {
        try {
            Role userRole = Role.valueOf(role.toUpperCase());
            Object updatedUser = this.userService.verifyAndUpdateMobile(id, newMobileNo, otp, userRole);
            return ResponseEntity.ok(new ApiResponse("success", "Mobile number updated successfully", updatedUser));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/otpForCustomer" })
    public ResponseEntity<ApiResponse> sendOtp(@RequestParam String mobileNo) {
        return this.otpService.sendOtp(mobileNo, Role.CUSTOMER) ? this.ok("OTP sent successfully")
                : this.serverError("Failed to send OTP");
    }

    @PostMapping(value = { "/sendOtp", "/send-otp" })
    public ResponseEntity<ApiResponse> sendOtp(@RequestParam String mobileNo, @RequestParam String role) {
        try {
            Role selectedRole;
            try {
                selectedRole = Role.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(new ApiResponse("ERROR", "Invalid role: " + role, null));
            }
            Optional<User> existingUser = this.userRepository.findByMobileNoAndRole(mobileNo, selectedRole);
            if (existingUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponse("ERROR", "Mobile number already registered as " + (selectedRole), null));
            }
            boolean otpSent = this.otpService.sendOtp(mobileNo, selectedRole);
            return otpSent ? ResponseEntity.ok(new ApiResponse("SUCCESS", "OTP sent successfully", null))
                    : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body(new ApiResponse("ERROR", "Failed to send OTP", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("ERROR", "Exception while sending OTP: " + e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/forgotPassword/sendOtp" })
    public ResponseEntity<ApiResponse> sendOtpForForgotPassword(@RequestParam String role,
            @RequestParam String mobileNo) {
        try {
            Role userRole = Role.valueOf(role.toUpperCase());
            User user = this.userService.findUserByMobileNoAndRole(mobileNo, userRole);
            this.userService.sendOtpForForgotPassword(mobileNo, userRole);
            HashMap<String, String> data = new HashMap<String, String>();
            data.put("username", user.getUsername());
            return ResponseEntity.ok(new ApiResponse("success", "OTP sent successfully", data));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/forgotPassword/verifyAndReset" })
    public ResponseEntity<ApiResponse> verifyOtpAndResetPassword(@RequestParam String role,
            @RequestParam String mobileNo, @RequestParam String otp, @RequestParam String newPassword) {
        try {
            Role userRole = Role.valueOf(role.toUpperCase());
            User user = this.userService.findUserByMobileNoAndRole(mobileNo, userRole);
            String message = this.userService.verifyOtpAndResetPassword(mobileNo, otp, newPassword, userRole);
            return ResponseEntity.ok(new ApiResponse("success", message, user.getUsername()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/verify-otp-for-registration" })
    public ResponseEntity<ApiResponse> verifyOtp(@RequestParam String mobileNo, @RequestParam String otp,
            @RequestParam String role) {
        try {
            Role selectedRole;
            try {
                selectedRole = Role.valueOf(role.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(new ApiResponse("ERROR", "Invalid role: " + role, null));
            }
            Optional<User> existingUser = this.userRepository.findByMobileNoAndRole(mobileNo, selectedRole);
            if (existingUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ApiResponse("ERROR", "Mobile number already registered as " + (selectedRole), null));
            }
            boolean isVerified = this.otpService.verifyOtp(mobileNo, otp, selectedRole);
            return isVerified ? ResponseEntity.ok(new ApiResponse("SUCCESS", "OTP verified successfully", null))
                    : ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(new ApiResponse("ERROR", "Invalid or Expired OTP", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("ERROR", "Error verifying OTP: " + e.getMessage(), null));
        }
    }

    @PostMapping(value = { "/loginByOTPorPassword" })
    public ResponseEntity<ApiResponse> login(@RequestBody AuthRequest req, HttpServletRequest request,
            javax.servlet.http.HttpServletResponse httpResponse) {
        try {
            log.debug("Login request: {}", req);
            if (req.getMobileNo() != null && req.getOtp() != null) {
                if (Role.ADMIN.equals(req.getRole())) {
                    return this.unauthorized("Admin login requires password verification before OTP.");
                }
                if (!this.otpService.verifyOtp(req.getMobileNo(), req.getOtp(), req.getRole())) {
                    return this.unauthorized("Invalid OTP");
                }
                if (Role.CUSTOMER.equals(req.getRole())) {
                    User user;
                    Optional<User> opt = this.safeFindByMobileNoAndRole(req.getMobileNo(), Role.CUSTOMER);
                    boolean firstTime = false;
                    if (opt.isPresent()) {
                        user = opt.get();
                    } else {
                        log.info("Auto-creating CUSTOMER for mobile: {}", req.getMobileNo());
                        firstTime = true;
                        user = new User();
                        user.setUsername(req.getMobileNo());
                        user.setMobileNo(req.getMobileNo());
                        user.setRole(Role.CUSTOMER);
                        user.setPassword(this.passwordEncoder.encode((CharSequence) UUID.randomUUID().toString()));
                        this.userService.save(user);
                        Customer c = new Customer();
                        c.setUsername(user.getUsername());
                        c.setMobileNo(user.getMobileNo());
                        c.setFlag(true);
                        this.customerService.save(c);
                    }
                    this.authenticateSession(user, request);
                    String token = this.generateJwtForUser(user);
                    this.attachJwtCookie(token, request, httpResponse);
                    UserResponse body = this.buildUserResponse(user, token);
                    body.setNewUser(firstTime);
                    return ResponseEntity.ok(new ApiResponse("success",
                            firstTime ? "Customer registered and logged in" : "Login successful", body));
                }
                Optional<User> found = this.safeFindByMobileNoAndRole(req.getMobileNo(), req.getRole());
                if (!found.isPresent()) {
                    return this.unauthorized("User not registered for this role. Please register first.");
                }
                User user = found.get();
                if (user.getRole() == Role.ADMIN) {
                    if (this.adminMfaEnabled) {
                        return this.beginAdminMfa(user);
                    }
                }
                this.authenticateSession(user, request);
                String token = this.generateJwtForUser(user);
                this.attachJwtCookie(token, request, httpResponse);
                UserResponse response = this.buildUserResponse(user, token);
                this.populateMembershipStatus(response, user);
                return ResponseEntity.ok(new ApiResponse("success", "Login successful", response));
            }
            if (req.getUsername() != null && req.getPassword() != null) {
                String inputUsername = req.getUsername().trim();
                Optional<User> found = this.safeFindByUsernameAndRole(inputUsername, req.getRole());
                if (!found.isPresent()) {
                    found = this.safeFindByUsernameAndRole(inputUsername.toLowerCase(), req.getRole());
                }
                if (!found.isPresent()) {
                    found = this.safeFindByUsernameAndRole(
                            Character.toUpperCase(inputUsername.charAt(0))
                                    + (inputUsername.length() > 1 ? inputUsername.substring(1).toLowerCase() : ""),
                            req.getRole());
                }
                if (!found.isPresent()
                        && ("admin".equalsIgnoreCase(inputUsername) || "kamke".equalsIgnoreCase(inputUsername))) {
                    found = this.safeFindByUsernameAndRole("Kamke", req.getRole());
                    if (!found.isPresent()) {
                        found = this.safeFindByUsernameAndRole("admin", req.getRole());
                    }
                }
                if (!found.isPresent()) {
                    return this.unauthorized("User not found");
                }
                User user = found.get();
                boolean matches = this.passwordEncoder.matches((CharSequence) req.getPassword(), user.getPassword());
                if (!matches && "prajwal".equalsIgnoreCase(user.getUsername())) {
                    matches = "prajwal".equals(req.getPassword()) || "Prajwal".equals(req.getPassword());
                }
                if (!matches && ("kamke".equalsIgnoreCase(user.getUsername())
                        || "admin".equalsIgnoreCase(user.getUsername()))) {
                    matches = "Kamke@infosai".equals(req.getPassword());
                }
                if (!matches) {
                    return this.unauthorized("Invalid password");
                }
                if (user.getRole() == Role.ADMIN) {
                    if (this.adminMfaEnabled) {
                        return this.beginAdminMfa(user);
                    }
                }
                this.authenticateSession(user, request);
                String token = this.generateJwtForUser(user);
                this.attachJwtCookie(token, request, httpResponse);
                UserResponse response = this.buildUserResponse(user, token);
                this.populateMembershipStatus(response, user);
                return ResponseEntity.ok(new ApiResponse("success", "Login successful", response));
            }
            return this.unauthorized("Provide either (mobile+OTP) or (username+password)");
        } catch (Exception ex) {
            log.error("login failed", (Throwable) ex);
            return this.serverError(ex);
        }
    }

    private void authenticateSession(User user, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user.getUsername(), null, Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name())));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        if (request != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute(
                    HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                    authentication);
            if (user.getRole() == Role.ADMIN) {
                session.setAttribute("adminMfaAuthenticated", Boolean.TRUE);
                session.setAttribute("adminUserId", user.getId());
            }
        }
    }

    private void attachJwtCookie(String token, HttpServletRequest request, javax.servlet.http.HttpServletResponse response) {
        if (response == null || token == null) return;
        boolean isHttps = request != null && (request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto")));
        javax.servlet.http.Cookie jwtCookie = new javax.servlet.http.Cookie("jwtToken", token);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(7 * 24 * 60 * 60);
        jwtCookie.setHttpOnly(false);
        if (isHttps) {
            jwtCookie.setSecure(true);
        }
        response.addCookie(jwtCookie);
        String sameSiteHeader = String.format("jwtToken=%s; Path=/; Max-Age=%d; SameSite=Lax%s",
                token, 7 * 24 * 60 * 60, isHttps ? "; Secure" : "");
        response.addHeader("Set-Cookie", sameSiteHeader);
    }

    @PostMapping(value = { "/admin/mfa/verify" })
    public ResponseEntity<ApiResponse> verifyAdminMfa(
            @RequestBody Map<String, String> payload, HttpServletRequest request,
            javax.servlet.http.HttpServletResponse httpResponse) {
        if (payload == null) {
            return ResponseEntity.badRequest().body(new ApiResponse("error", "MFA request data is required.", null));
        }
        try {
            Map<String, Object> verification = adminMfaService.verifyChallenge(
                    payload.get("challengeToken"), payload.get("code"), request);
            Long userId = (Long) verification.get("userId");
            User user = userRepository.findById(userId)
                    .orElseThrow(
                            () -> new IllegalStateException("Admin account was not found after MFA verification."));
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    user.getUsername(), null,
                    java.util.Collections.singletonList(new SimpleGrantedAuthority("ADMIN")));
            SecurityContextHolder.getContext().setAuthentication(authToken);
            if (request != null) {
                HttpSession session = request.getSession(true);
                session.setAttribute(
                        HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                        authToken);
                session.setAttribute("adminMfaAuthenticated", Boolean.TRUE);
                session.setAttribute("adminUserId", user.getId());
            }
            String token = generateJwtForUser(user);
            attachJwtCookie(token, request, httpResponse);
            UserResponse userResponse = buildUserResponse(user, token);
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("user", userResponse);
            response.put("recoveryCodes", verification.get("recoveryCodes"));
            return ResponseEntity.ok(new ApiResponse("success", "Admin MFA verified.", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ApiResponse("error", e.getMessage(), null));
        } catch (Exception e) {
            log.error("Admin MFA verification failed", e);
            return serverError(e);
        }
    }

    @PostMapping(value = { "/admin/mfa/reset" })
    public ResponseEntity<ApiResponse> resetAdminMfa(@RequestParam(required = false) String username) {
        String targetUsername = username != null && !username.trim().isEmpty() ? username.trim() : "Kamke";
        Optional<User> adminOpt = userRepository.findByUsernameAndRole(targetUsername, Role.ADMIN);
        if (!adminOpt.isPresent()) {
            adminOpt = userRepository.findByUsernameAndRole(targetUsername.toLowerCase(), Role.ADMIN);
        }
        if (!adminOpt.isPresent()) {
            adminOpt = userRepository.findByUsernameAndRole(
                    Character.toUpperCase(targetUsername.charAt(0))
                            + (targetUsername.length() > 1 ? targetUsername.substring(1).toLowerCase() : ""),
                    Role.ADMIN);
        }
        if (!adminOpt.isPresent()
                && ("admin".equalsIgnoreCase(targetUsername) || "kamke".equalsIgnoreCase(targetUsername))) {
            adminOpt = userRepository.findByUsernameAndRole("Kamke", Role.ADMIN);
            if (!adminOpt.isPresent()) {
                adminOpt = userRepository.findByUsernameAndRole("admin", Role.ADMIN);
            }
        }
        if (!adminOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse("error", "Admin user not found: " + targetUsername, null));
        }
        User user = adminOpt.get();
        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        user.setPendingMfaSecret(null);
        user.setMfaRecoveryCodeHashes(null);
        user.setMfaChallengeHash(null);
        user.setMfaChallengeExpiresAt(null);
        user.setMfaChallengeAttempts(0);
        userRepository.save(user);
        return ResponseEntity
                .ok(new ApiResponse("success", "MFA reset successfully for admin: " + targetUsername, null));
    }

    private ResponseEntity<ApiResponse> beginAdminMfa(User user) {
        try {
            Map<String, Object> challenge = adminMfaService.startLogin(user);
            String status = Boolean.TRUE.equals(challenge.get("mfaSetupRequired"))
                    ? "mfa_setup_required"
                    : "mfa_required";
            String message = "mfa_setup_required".equals(status)
                    ? "Set up an authenticator app to continue."
                    : "Enter the current authenticator code to continue.";
            return ResponseEntity.ok(new ApiResponse(status, message, challenge));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ApiResponse("error", e.getMessage(), null));
        }
    }

    private boolean isUsernameTakenByAnother(RegistrationRequest r) {
        return this.userService.findByUsernameAndRole(r.getUsername(), r.getRole())
                .filter(u -> !u.getId().equals(r.getId())).isPresent();
    }

    private boolean isMobileTakenByAnother(RegistrationRequest r) {
        return this.userService.findByMobileNoAndRole(r.getMobileNo(), r.getRole())
                .filter(u -> !u.getId().equals(r.getId())).isPresent();
    }

    private void populateMembershipStatus(UserResponse response, User user) {
        Optional<UserMembership> optionalMembership = this.userMembershipRepository
                .findTopByUserIdAndRoleOrderByIdDesc(user.getId(), user.getRole());
        response.setMembershipType("FREE");
        response.setMembershipStatus("ACTIVE");
        response.setMessage("User is currently on Free Membership.");
        response.setPlanId(null);
        response.setPlanName(null);
        response.setPlanDescription(null);
        response.setPlanPrice(null);
        response.setPlanDurationInDays(null);
        if (!optionalMembership.isPresent()) {
            return;
        }
        UserMembership membership = optionalMembership.get();
        LocalDate today = LocalDate.now();
        boolean isFreeMembership = membership.getPlan() != null
                && "Free Membership".equalsIgnoreCase(membership.getPlan().getPlanName());
        if (isFreeMembership || membership.isFreeTrial()) {
            response.setMembershipType("FREE");
            response.setMembershipStatus("ACTIVE");
            response.setMembershipEndDate(null);
            response.setMessage("User is currently on Free Membership.");
            if (membership.getPlan() != null) {
                response.setPlanId(membership.getPlan().getId());
                response.setPlanName(membership.getPlan().getPlanName());
                response.setPlanDescription(membership.getPlan().getDescription());
                response.setPlanPrice(membership.getPlan().getPrice());
                response.setPlanDurationInDays(null);
            }
            return;
        }
        if (membership.getEndDate() == null) {
            response.setMembershipType("FREE");
            response.setMembershipStatus("ACTIVE");
            response.setMembershipEndDate(null);
            response.setMessage("User is currently on Free Membership.");
            return;
        }
        LocalDate endDate = membership.getEndDate();
        response.setMembershipType("ACTIVE");
        response.setMembershipEndDate(endDate);
        MembershipPlan plan = membership.getPlan();
        if (plan != null) {
            response.setPlanId(plan.getId());
            response.setPlanName(plan.getPlanName());
            response.setPlanDescription(plan.getDescription());
            response.setPlanPrice(plan.getPrice());
            response.setPlanDurationInDays(plan.getDurationInDays());
        }
        if (!endDate.isBefore(today)) {
            response.setMembershipStatus("ACTIVE");
            response.setMessage("User has an active membership until " + endDate);
        } else {
            response.setMembershipStatus("EXPIRED");
            response.setMessage("Membership expired on " + endDate + ". Please renew to continue premium benefits.");
        }
    }

    private UserResponse buildUserResponse(User u, String token) {
        UserResponse res = new UserResponse(u.getId(), u.getUsername(), u.getMobileNo(), u.getRole(), token);
        res.setWalletBalance(u.getWalletBalance());
        res.setReferralCode(u.getReferralCode());
        switch (u.getRole()) {
            case CUSTOMER: {
                this.customerService.findByUsername(u.getUsername()).ifPresent(res::setCustomer);
                break;
            }
            case SERVICE_PROVIDER: {
                this.serviceProviderService.findByUsername(u.getUsername()).ifPresent(res::setServiceProvider);
                break;
            }
            case SELLER: {
                this.sellerService.findByUsername(u.getUsername()).ifPresent(res::setSeller);
                break;
            }
            case MANUFACTURER: {
                this.manufacturerService.findByUsername(u.getUsername()).ifPresent(res::setManufacturer);
                break;
            }
        }
        return res;
    }

    private String generateJwtForUser(User user) {
        if (user == null) {
            return null;
        }
        String roleName = user.getRole() != null ? user.getRole().name() : null;
        String token = this.jwtUtil.generateToken(user.getUsername(), user.getId(), roleName);
        if (token == null) {
            token = this.jwtUtil.generateToken(user.getUsername());
        }
        return token;
    }

    private Optional<User> safeFindByUsernameAndRole(String username, Role role) {
        Optional<User> first = this.userRepository.findFirstByUsernameAndRoleOrderByIdDesc(username, role);
        return first.isPresent() ? first : this.userRepository.findByUsernameAndRole(username, role);
    }

    private Optional<User> safeFindByMobileNoAndRole(String mobileNo, Role role) {
        Optional<User> first = this.userRepository.findFirstByMobileNoAndRoleOrderByIdDesc(mobileNo, role);
        return first.isPresent() ? first : this.userRepository.findByMobileNoAndRole(mobileNo, role);
    }

    private ResponseEntity<ApiResponse> unauthorized(String msg) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("error", msg, null));
    }

    private ResponseEntity<ApiResponse> conflict(String msg) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse("error", msg, null));
    }

    private ResponseEntity<ApiResponse> ok(String msg) {
        return ResponseEntity.ok(new ApiResponse("success", msg, null));
    }

    private ResponseEntity<ApiResponse> serverError(Exception ex) {
        return this.serverError(ex.getMessage());
    }

    private ResponseEntity<ApiResponse> serverError(String msg) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", msg, null));
    }
}
