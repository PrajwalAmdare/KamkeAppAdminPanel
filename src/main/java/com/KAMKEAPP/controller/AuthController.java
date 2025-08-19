package com.KAMKEAPP.controller;

import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.KAMKEAPP.DTOs.*;
import com.KAMKEAPP.model.*;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final CustomerService customerService;
    private final ManufacturerService manufacturerService;
    private final SellerService sellerService;
    private final ServiceProviderService serviceProviderService;
    private final OtpService otpService;

    public AuthController(
            JwtUtil jwtUtil,
            UserRepository userRepository,
            UserService userService,
            PasswordEncoder passwordEncoder,
            CustomerService customerService,
            ManufacturerService manufacturerService,
            SellerService sellerService,
            ServiceProviderService serviceProviderService,
            OtpService otpService) {

        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.customerService = customerService;
        this.manufacturerService = manufacturerService;
        this.sellerService = sellerService;
        this.serviceProviderService = serviceProviderService;
        this.otpService = otpService;
    }

    @Autowired
    private FileStorageService fileStorageService;

       
    @PostMapping("/registerOrUpdate")
    public ResponseEntity<ApiResponse> registerOrUpdate(@RequestBody RegistrationRequest req) {
        try {
            // ---------- CUSTOMER-specific handling ----------
            if (Role.CUSTOMER.equals(req.getRole())) {
                if (req.getId() <= 0) {
                    return conflict("Customers do not need to register, just login with mobile + OTP.");
                } else {
                    if (isUsernameTakenByAnother(req)) {
                        return conflict("Username already exists. Try a different one.");
                    }

                    if (isMobileTakenByAnother(req)) {
                        return conflict("Mobile number already registered.");
                    }

                    User user = updateExisting(req);
                    String token = jwtUtil.generateToken(user.getUsername());
                    UserResponse body = buildUserResponse(user, token);

                    return ResponseEntity.ok(new ApiResponse("success",
                            "Customer profile updated successfully", body));
                }
            }

            // ---------- Uniqueness checks for other roles ----------
            if (isUsernameTakenByAnother(req)) {
                return conflict("Username already exists. Try a different one.");
            }

            if (isMobileTakenByAnother(req)) {
                return conflict("Mobile number already registered.");
            }

            // ---------- Create or update for other roles ----------
            User user = req.getId() > 0
                    ? updateExisting(req)
                    : createNew(req);

            String token = jwtUtil.generateToken(user.getUsername());
            UserResponse body = buildUserResponse(user, token);

            return ResponseEntity.ok(new ApiResponse("success",
                    "User registered/updated successfully", body));

        } catch (Exception ex) {
            log.error("registerOrUpdate failed", ex);
            return serverError(ex);
        }
    }



       
        @PostMapping("/send-otp")
        public ResponseEntity<ApiResponse> sendOtp(@RequestParam String mobileNo) {
            return otpService.sendOtp(mobileNo)
                    ? ok("OTP sent successfully")
                    : serverError("Failed to send OTP");
        }

      
        @PostMapping("/loginByOTPorPassword")
        public ResponseEntity<ApiResponse> login(@RequestBody AuthRequest req) {

            try {
                log.debug("Login request: {}", req);

                /* ---------  A.  CUSTOMER  mobile+OTP flow  (auto‑register)  -------- */
                if (Role.CUSTOMER.equals(req.getRole())
                        && req.getMobileNo() != null
                        && req.getOtp() != null) {

                    // 1) verify OTP
                    if (!otpService.verifyOtp(req.getMobileNo(), req.getOtp())) {
                        return unauthorized("Invalid OTP");
                    }

                    // 2) existing customer?
                    Optional<User> opt = userRepository
                            .findByMobileNoAndRole(req.getMobileNo(), Role.CUSTOMER);

                    User user;
                    boolean firstTime = false;

                    if (opt.isPresent()) {
                        user = opt.get(); // already registered
                    } else {
                    	
                    	log.info("No existing CUSTOMER found for mobile: {}", req.getMobileNo());
                        /* --- First‑time login: auto‑create User + Customer --- */
                        firstTime = true;

                        user = new User();
                        user.setUsername(req.getMobileNo());          // username = mobile
                        user.setMobileNo(req.getMobileNo());
                        user.setRole(Role.CUSTOMER);
                        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                        try {
                            userService.save(user);
                            log.info("New User saved: {}", user.getUsername());
                        } catch (Exception e) {
                            log.error("Failed to save new user", e);
                        }

                        Customer c = new Customer();
                        c.setUsername(user.getUsername());
                        c.setMobileNo(user.getMobileNo());
                        c.setFlag(true);
                        try {
                            customerService.save(c);
                            log.info("New Customer saved: {}", c.getUsername());
                        } catch (Exception e) {
                            log.error("Failed to save new customer", e);
                        }
                    }

                    // 3) JWT & response
                    String token = jwtUtil.generateToken(user.getUsername());
                    UserResponse body = buildUserResponse(user, token);
                    body.setNewUser(firstTime);

                    return ResponseEntity.ok(new ApiResponse(
                            "success",
                            firstTime ? "Customer registered and logged in" : "Login successful",
                            body));
                }

                /* ---------  B.  Other login paths (existing logic) -------- */
                Optional<User> found =
                        (req.getUsername() != null && req.getPassword() != null)
                                ? userRepository.findByUsernameAndRole(req.getUsername(), req.getRole())
                                : (req.getMobileNo() != null && req.getOtp() != null)
                                    ? userRepository.findByMobileNoAndRole(req.getMobileNo(), req.getRole())
                                    : Optional.empty();

                if (!found.isPresent()) {
                    return unauthorized("User not found");
                }

                User user = found.get();

                // username + password
                if (req.getUsername() != null &&
                    !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                    return unauthorized("Invalid password");
                }
                // mobile + OTP
                if (req.getMobileNo() != null &&
                    !otpService.verifyOtp(req.getMobileNo(), req.getOtp())) {
                    return unauthorized("Invalid OTP");
                }

                String token = jwtUtil.generateToken(user.getUsername());
                UserResponse body = buildUserResponse(user, token);

                return ResponseEntity.ok(new ApiResponse("success", "Login successful", body));

            } catch (Exception ex) {
                log.error("login failed", ex);
                return serverError(ex);
            }
        }

      
        private boolean isUsernameTakenByAnother(RegistrationRequest r) {
            return userService.findByUsernameAndRole(r.getUsername(),r.getRole())
                    .filter(u -> !u.getId().equals(r.getId()))
                    .isPresent();
        }

        private boolean isMobileTakenByAnother(RegistrationRequest r) {
            return userService.findByMobileNoAndRole(r.getMobileNo(), r.getRole())
                    .filter(u -> !u.getId().equals(r.getId()))
                    .isPresent();
        }

        /* ---------- create / update ---------- */
        private User createNew(RegistrationRequest r) {
            User u = new User();
            u.setUsername(r.getUsername());
            u.setPassword(passwordEncoder.encode(r.getPassword()));
            u.setMobileNo(r.getMobileNo());
            u.setRole(r.getRole());
            userService.save(u);
            upsertRoleDetails(r);
            return u;
        }

        private User updateExisting(RegistrationRequest r) {
            User u = userService.findById(r.getId())
                    .orElseThrow(() -> new IllegalStateException("User not found"));
            u.setUsername(r.getUsername());
            u.setMobileNo(r.getMobileNo());
            u.setRole(r.getRole());

            if (r.getPassword() != null && !r.getPassword().isEmpty()) {
                u.setPassword(passwordEncoder.encode(r.getPassword()));
            }
            userService.save(u);
            upsertRoleDetails(r);
            return u;
        }

        /* ---------- create / update role‑specific tables ---------- */
        private void upsertRoleDetails(RegistrationRequest r) {
            switch (r.getRole()) {
                case CUSTOMER:
                    // Only update if customer exists
                    Customer c = customerService.findByUsername(r.getUsername())
                            .orElse(new Customer());
                    c.setUsername(r.getUsername());
                    c.setName(r.getName());
                    c.setMobileNo(r.getMobileNo());
                    c.setAddress(r.getAddress());
                    c.setEmail(r.getEmail());
                    c.setFlag(true); // or keep as is from DB
                    customerService.save(c);
                    break;

                case SERVICE_PROVIDER:
                    ServiceProvider sp = serviceProviderService.findByUsername(r.getUsername())
                            .orElse(new ServiceProvider());
                    sp.setUsername(r.getUsername());
                    sp.setName(r.getName());
                    sp.setMobileNo(r.getMobileNo());
                    sp.setAddress(r.getAddress());
                    sp.setEmail(r.getEmail());
                    sp.setFlag(true);
                    sp.setTypeOfProfession(r.getTypeOfProfession());
                    sp.setModeOfService(r.getModeOfService());
                    sp.setTeamOf(r.getTeamOf());
                    sp.setGender(r.getGender());
                    sp.setProviderName(r.getProviderName());
                    sp.setAvailibility(r.getAvailibility());
                    sp.setLatitude(r.getLatitude());
                    sp.setLongitude(r.getLongitude());
                    serviceProviderService.save(sp);
                    break;

                case SELLER:
                    Seller s = sellerService.findByUsername(r.getUsername())
                            .orElse(new Seller());
                    s.setUsername(r.getUsername());
                    s.setName(r.getName());
                    s.setMobileNo(r.getMobileNo());
                    s.setEmail(r.getEmail());
                    s.setAddress(r.getAddress());
                    s.setFlag(true);
                    s.setSellerType(r.getSellerType());
                    s.setShopName(r.getShopName());
                    s.setShopOpenTime(r.getShopOpenTime());
                    s.setShopCloseTime(r.getShopCloseTime());
                    s.setLatitude(r.getLatitude());
                    s.setLongitude(r.getLongitude());
                    sellerService.save(s);
                    break;

                case MANUFACTURER:
                    Manufacturer m = manufacturerService.findByUsername(r.getUsername())
                            .orElse(new Manufacturer());
                    m.setUsername(r.getUsername());
                    m.setName(r.getName());
                    m.setMobileNo(r.getMobileNo());
                    m.setEmail(r.getEmail());
                    m.setAddress(r.getAddress());
                    m.setFlag(true);
                    manufacturerService.save(m);
                    break;

                default:
                    // ADMIN or unknown role – no extra data to save
                    break;
            }
        }

        /* ---------- build composite response ---------- */
        private UserResponse buildUserResponse(User u, String token) {
            UserResponse res = new UserResponse(
                    u.getId(), u.getUsername(), u.getMobileNo(), u.getRole(), token);

            switch (u.getRole()) {
                case CUSTOMER:
                    customerService.findByUsername(u.getUsername()).ifPresent(res::setCustomer);
                    break;
                case SERVICE_PROVIDER:
                    serviceProviderService.findByUsername(u.getUsername()).ifPresent(res::setServiceProvider);
                    break;
                case SELLER:
                    sellerService.findByUsername(u.getUsername()).ifPresent(res::setSeller);
                    break;
                case MANUFACTURER:
                    manufacturerService.findByUsername(u.getUsername()).ifPresent(res::setManufacturer);
                    break;
                default:
                    break;
            }
            return res;
        }

        /* ---------- response helpers ---------- */
        private ResponseEntity<ApiResponse> unauthorized(String msg) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("error", msg, null));
        }

        private ResponseEntity<ApiResponse> conflict(String msg) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse("error", msg, null));
        }

        private ResponseEntity<ApiResponse> ok(String msg) {
            return ResponseEntity.ok(new ApiResponse("success", msg, null));
        }

        private ResponseEntity<ApiResponse> serverError(Exception ex) {
            return serverError(ex.getMessage());
        }

        private ResponseEntity<ApiResponse> serverError(String msg) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse("error", msg, null));
        }
    }
