package com.KAMKEAPP.controller;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import javax.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.KAMKEAPP.DTOs.*;
import com.KAMKEAPP.model.*;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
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
	private final ServiceProviderRepository serviceProviderRepository;
	private final SellerRepository sellerRepository;
	private final CustomerRepository customerRepository;
	private final ManufacturerRepository manufacturerRepository;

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

	@Autowired
	private FileStorageService fileStorageService;
	
	@Autowired
	private MembershipPlanRepository membershipPlanRepository;

	@Autowired
	private PaymentService paymentService;

	@Autowired
	private UserMembershipRepository userMembershipRepository;



	@PostMapping("/registerOrUpdate")
	@Transactional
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

	                return ResponseEntity.ok(new ApiResponse("success", "Customer profile updated successfully", body));
	            }
	        }

	        // ---------- Uniqueness checks for other roles ----------
	        boolean isNewRegistration = req.getId() <= 0;
	        if (isNewRegistration && !otpService.isVerified(req.getMobileNo(), req.getRole())) {
	            return unauthorized("Please verify your mobile number with OTP before registration.");
	        }
	        if (isUsernameTakenByAnother(req)) {
	            return conflict("Username already exists. Try a different one.");
	        }
	        if (isMobileTakenByAnother(req)) {
	            return conflict("Mobile number already registered.");
	        }

	        User user = isNewRegistration ? createNew(req) : updateExisting(req);
	        String token = jwtUtil.generateToken(user.getUsername());
	        UserResponse body = buildUserResponse(user, token);

	        // ---------- Free trial assignment only for new registration ----------
	        if (isNewRegistration) {
	            assignFreeMembership(user);
	            body.setMembershipType("FREE_TRIAL");
	            body.setMembershipStatus("ACTIVE");
	            body.setMessage("User is currently on free trial.");
	        }else {
	        	populateMembershipStatus(body, user);
	        }

	        return ResponseEntity.ok(new ApiResponse("success", "User registered/updated successfully", body));
	    } catch (Exception ex) {
	        log.error("registerOrUpdate failed", ex);
	        return serverError(ex);
	    }
	}
	/* ---------- create / update ---------- */
	private User createNew(RegistrationRequest r) {
	    User u = new User();
	    u.setUsername(r.getUsername());
	    u.setPassword(passwordEncoder.encode(r.getPassword()));
	    u.setMobileNo(r.getMobileNo());
	    u.setRole(r.getRole());
	    userService.save(u);

	    upsertRoleDetails(r, u);

	    return u;
	}

	private User updateExisting(RegistrationRequest r) {
	    User u = userService.findById(r.getId())
	        .orElseThrow(() -> new IllegalStateException("User not found"));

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
	        u.setPassword(passwordEncoder.encode(r.getPassword()));
	    }
	    userService.save(u);

	    upsertRoleDetails(r, u);

	    return u;
	}


	/* ---------- create / update role‑specific tables ---------- */
	private void upsertRoleDetails(RegistrationRequest r, User u) {
	    switch (u.getRole()) {
	        case CUSTOMER:
	            Customer c = customerService.findByUsername(u.getUsername())
	                .orElseGet(() -> {
	                    Customer newCustomer = new Customer();
	                    newCustomer.setFlag(true); // Set flag only on creation
	                    return newCustomer;
	                });
	            c.setUsername(u.getUsername());

	            if (r.getName() != null && !r.getName().isEmpty()) c.setName(r.getName());
	            if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) c.setMobileNo(r.getMobileNo());
	            if (r.getAddress() != null && !r.getAddress().isEmpty()) c.setAddress(r.getAddress());
	            if (r.getEmail() != null && !r.getEmail().isEmpty()) c.setEmail(r.getEmail());

	            customerService.save(c);
	            break;

	        case SERVICE_PROVIDER:
	            ServiceProvider sp = serviceProviderService.findByUsername(u.getUsername())
	                .orElseGet(() -> {
	                    ServiceProvider newSp = new ServiceProvider();
	                    newSp.setFlag(true);
	                    return newSp;
	                });
	            sp.setUsername(u.getUsername());

	            if (r.getName() != null && !r.getName().isEmpty()) sp.setName(r.getName());
	            if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) sp.setMobileNo(r.getMobileNo());
	            if (r.getAddress() != null && !r.getAddress().isEmpty()) sp.setAddress(r.getAddress());
	            if (r.getEmail() != null && !r.getEmail().isEmpty()) sp.setEmail(r.getEmail());

	            if (r.getTypeOfProfession() != null && !r.getTypeOfProfession().isEmpty())
	                sp.setTypeOfProfession(r.getTypeOfProfession());
	            if (r.getModeOfService() != null && !r.getModeOfService().isEmpty())
	                sp.setModeOfService(r.getModeOfService());
	            if (r.getTeamOf() != null && !r.getTeamOf().isEmpty())
	                sp.setTeamOf(r.getTeamOf());
	            if (r.getGender() != null && !r.getGender().isEmpty())
	                sp.setGender(r.getGender());
	            if (r.getProviderName() != null && !r.getProviderName().isEmpty())
	                sp.setProviderName(r.getProviderName());
	            if (r.getAvailibility() != null)
	                sp.setAvailibility(r.getAvailibility());
	            if (r.getLatitude() != null)
	                sp.setLatitude(r.getLatitude());
	            if (r.getLongitude() != null)
	                sp.setLongitude(r.getLongitude());

	            serviceProviderService.save(sp);
	            break;

	        case SELLER:
	            Seller s = sellerService.findByUsername(u.getUsername())
	                .orElseGet(() -> {
	                    Seller newSeller = new Seller();
	                    newSeller.setFlag(true);
	                    return newSeller;
	                });
	            s.setUsername(u.getUsername());

	            if (r.getName() != null && !r.getName().isEmpty()) s.setName(r.getName());
	            if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) s.setMobileNo(r.getMobileNo());
	            if (r.getEmail() != null && !r.getEmail().isEmpty()) s.setEmail(r.getEmail());
	            if (r.getAddress() != null && !r.getAddress().isEmpty()) s.setAddress(r.getAddress());

	            if (r.getSellerType() != null && !r.getSellerType().isEmpty())
	                s.setSellerType(r.getSellerType());
	            if (r.getShopName() != null && !r.getShopName().isEmpty())
	                s.setShopName(r.getShopName());
	            if (r.getShopOpenTime() != null && !r.getShopOpenTime().isEmpty())
	                s.setShopOpenTime(r.getShopOpenTime());
	            if (r.getShopCloseTime() != null && !r.getShopCloseTime().isEmpty())
	                s.setShopCloseTime(r.getShopCloseTime());
	            if (r.getLatitude() != null)
	                s.setLatitude(r.getLatitude());
	            if (r.getLongitude() != null)
	                s.setLongitude(r.getLongitude());

	            sellerService.save(s);
	            break;

	        case MANUFACTURER:
	            Manufacturer m = manufacturerService.findByUsername(u.getUsername())
	                .orElseGet(() -> {
	                    Manufacturer newM = new Manufacturer();
	                    newM.setFlag(true);
	                    return newM;
	                });
	            m.setUsername(u.getUsername());

	            if (r.getName() != null && !r.getName().isEmpty()) m.setName(r.getName());
	            if (r.getMobileNo() != null && !r.getMobileNo().isEmpty()) m.setMobileNo(r.getMobileNo());
	            if (r.getEmail() != null && !r.getEmail().isEmpty()) m.setEmail(r.getEmail());
	            if (r.getAddress() != null && !r.getAddress().isEmpty()) m.setAddress(r.getAddress());

	            manufacturerService.save(m);
	            break;

	        default:
	            // ADMIN or unknown role - no extra data to save
	            break;
	    }
	}
	
	 private void assignFreeMembership(User user) {
	        if (user.getRole() == Role.CUSTOMER) return;

	        boolean alreadyMember = userMembershipRepository.existsByUserIdAndRole(user.getId(), user.getRole());
	        if (!alreadyMember) {
	            MembershipPlan trial = membershipPlanRepository.findByPlanNameAndPlanFor("Free Trial",user.getRole().name()).orElseGet(() -> {
	                MembershipPlan plan = new MembershipPlan(user.getRole().name(), "Free Trial",
	                        "First-time 30-day complimentary membership", 0.0, 30);
	                return membershipPlanRepository.save(plan);
	            });

	            UserMembership membership = new UserMembership();
	            membership.setUserId(user.getId());
	            membership.setPlanFor(trial.getPlanFor());
	            membership.setPlan(trial);
	            membership.setRole(user.getRole());
	            membership.setStartDate(LocalDate.now());
	            membership.setEndDate(LocalDate.now().plusDays(trial.getDurationInDays()));
	            membership.setFreeTrial(true);
	            membership.setStatus("ACTIVE");

	            userMembershipRepository.save(membership);
	            log.info("Assigned free membership to {}", user.getUsername());
	        }
	    }


	@PostMapping("sendOtpForUpdateMobile")
	public ResponseEntity<ApiResponse> requestMobileUpdate(@RequestParam String role, @RequestParam Long id,
			@RequestParam String newMobileNo) {

		try {
			Role userRole = Role.valueOf(role.toUpperCase());
			String message = userService.requestMobileUpdate(id, newMobileNo, userRole);
			return ResponseEntity.ok(new ApiResponse("success", message, null));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	// Step 2: Verify OTP and update number
	@PostMapping("UpdateMobile")
	public ResponseEntity<ApiResponse> verifyAndUpdateMobile(@RequestParam String role, @RequestParam Long id,
			@RequestParam String newMobileNo, @RequestParam String otp) {

		try {
			Role userRole = Role.valueOf(role.toUpperCase());
			Object updatedUser = userService.verifyAndUpdateMobile(id, newMobileNo, otp, userRole);
			return ResponseEntity.ok(new ApiResponse("success", "Mobile number updated successfully", updatedUser));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(new ApiResponse("error", e.getMessage(), null));
		}
	}

	@PostMapping("/otpForCustomer")
	public ResponseEntity<ApiResponse> sendOtp(@RequestParam String mobileNo) {
		return otpService.sendOtp(mobileNo) ? ok("OTP sent successfully") : serverError("Failed to send OTP");
	}

	@PostMapping("/send-otp")
	public ResponseEntity<ApiResponse> sendOtp(@RequestParam String mobileNo, @RequestParam String role) {
		try {
			Role selectedRole;
			try {
				selectedRole = Role.valueOf(role.toUpperCase());
			} catch (IllegalArgumentException e) {
				return ResponseEntity.badRequest().body(new ApiResponse("ERROR", "Invalid role: " + role, null));
			}

			// Check if mobile already registered for this role
			Optional<User> existingUser = userRepository.findByMobileNoAndRole(mobileNo, selectedRole);
			if (existingUser.isPresent()) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new ApiResponse("ERROR", "Mobile number already registered as " + selectedRole, null));
			}

			// Send OTP
			boolean otpSent = otpService.sendOtp(mobileNo);

			return otpSent ? ResponseEntity.ok(new ApiResponse("SUCCESS", "OTP sent successfully", null))
					: ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
							.body(new ApiResponse("ERROR", "Failed to send OTP", null));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("ERROR", "Exception while sending OTP: " + e.getMessage(), null));
		}
	}
	
	@PostMapping("/forgotPassword/sendOtp")
	public ResponseEntity<ApiResponse> sendOtpForForgotPassword(
	        @RequestParam String role,
	        @RequestParam String mobileNo) {

	    try {
	        Role userRole = Role.valueOf(role.toUpperCase());
	        String message = userService.sendOtpForForgotPassword(mobileNo, userRole);
	        return ResponseEntity.ok(new ApiResponse("success", message, null));
	    } catch (RuntimeException e) {
	        return ResponseEntity.badRequest()
	                .body(new ApiResponse("error", e.getMessage(), null));
	    }
	}
	
	@PostMapping("/forgotPassword/verifyAndReset")
	public ResponseEntity<ApiResponse> verifyOtpAndResetPassword(
	        @RequestParam String role,
	        @RequestParam String mobileNo,
	        @RequestParam String otp,
	        @RequestParam String newPassword) {

	    try {
	        Role userRole = Role.valueOf(role.toUpperCase());
	        String message = userService.verifyOtpAndResetPassword(mobileNo, otp, newPassword, userRole);
	        return ResponseEntity.ok(new ApiResponse("success", message, null));
	    } catch (RuntimeException e) {
	        return ResponseEntity.badRequest()
	                .body(new ApiResponse("error", e.getMessage(), null));
	    }
	}

	@PostMapping("/verify-otp-for-registration")
	public ResponseEntity<ApiResponse> verifyOtp(@RequestParam String mobileNo, @RequestParam String otp,
			@RequestParam String role) {
		try {
			Role selectedRole;
			try {
				selectedRole = Role.valueOf(role.toUpperCase());
			} catch (IllegalArgumentException e) {
				return ResponseEntity.badRequest().body(new ApiResponse("ERROR", "Invalid role: " + role, null));
			}

			// Double-check mobile isn’t already registered for this role
			Optional<User> existingUser = userRepository.findByMobileNoAndRole(mobileNo, selectedRole);
			if (existingUser.isPresent()) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new ApiResponse("ERROR", "Mobile number already registered as " + selectedRole, null));
			}

			// Verify OTP and mark mobile+role as verified
			boolean isVerified = otpService.verifyOtp(mobileNo, otp, selectedRole);

			return isVerified ? ResponseEntity.ok(new ApiResponse("SUCCESS", "OTP verified successfully", null))
					: ResponseEntity.status(HttpStatus.BAD_REQUEST)
							.body(new ApiResponse("ERROR", "Invalid or Expired OTP", null));

		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse("ERROR", "Error verifying OTP: " + e.getMessage(), null));
		}
	}

	@PostMapping("/loginByOTPorPassword")
	public ResponseEntity<ApiResponse> login(@RequestBody AuthRequest req) {

		try {
			log.debug("Login request: {}", req);

			/* --------- A. CUSTOMER mobile+OTP flow (auto‑register) -------- */
			if (Role.CUSTOMER.equals(req.getRole()) && req.getMobileNo() != null && req.getOtp() != null) {

				// 1) verify OTP
				if (!otpService.verifyOtp(req.getMobileNo(), req.getOtp(), req.getRole())) {
					return unauthorized("Invalid OTP");
				}

				// 2) existing customer?
				Optional<User> opt = userRepository.findByMobileNoAndRole(req.getMobileNo(), Role.CUSTOMER);

				User user;
				boolean firstTime = false;

				if (opt.isPresent()) {
					user = opt.get(); // already registered
				} else {

					log.info("No existing CUSTOMER found for mobile: {}", req.getMobileNo());
					/* --- First‑time login: auto‑create User + Customer --- */
					firstTime = true;

					user = new User();
					user.setUsername(req.getMobileNo()); // username = mobile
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

				return ResponseEntity.ok(new ApiResponse("success",
						firstTime ? "Customer registered and logged in" : "Login successful", body));
			}

			/* --------- B. Other login paths (existing logic) -------- */
			Optional<User> found = (req.getUsername() != null && req.getPassword() != null)
					? userRepository.findByUsernameAndRole(req.getUsername(), req.getRole())
					: (req.getMobileNo() != null && req.getOtp() != null)
							? userRepository.findByMobileNoAndRole(req.getMobileNo(), req.getRole())
							: Optional.empty();

			if (!found.isPresent()) {
				return unauthorized("User not found");
			}

			User user = found.get();

			// username + password
			if (req.getUsername() != null && !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
				return unauthorized("Invalid password");
			}
			// mobile + OTP
			if (req.getMobileNo() != null && !otpService.verifyOtp(req.getMobileNo(), req.getOtp(), req.getRole())) {
				return unauthorized("Invalid OTP");
			}

			String token = jwtUtil.generateToken(user.getUsername());
			UserResponse response = buildUserResponse(user, token);

			populateMembershipStatus(response, user);			
			return ResponseEntity.ok(new ApiResponse("success", "Login successful", response));


		} catch (Exception ex) {
			log.error("login failed", ex);
			return serverError(ex);
		}
	}

	private boolean isUsernameTakenByAnother(RegistrationRequest r) {
		return userService.findByUsernameAndRole(r.getUsername(), r.getRole()).filter(u -> !u.getId().equals(r.getId()))
				.isPresent();
	}

	private boolean isMobileTakenByAnother(RegistrationRequest r) {
		return userService.findByMobileNoAndRole(r.getMobileNo(), r.getRole()).filter(u -> !u.getId().equals(r.getId()))
				.isPresent();
	}
	
	
	private void populateMembershipStatus(UserResponse response, User user) {
	    Optional<UserMembership> optionalMembership =
	            userMembershipRepository.findTopByUserIdAndRoleOrderByIdDesc(user.getId(), user.getRole());

	    
	    if (optionalMembership.isPresent()) {
	        log.info("Latest membership found for userId={} role={} -> id={}, freeTrial={}, endDate={}",
	                user.getId(),
	                user.getRole(),
	                optionalMembership.get().getId(),
	                optionalMembership.get().isFreeTrial(),
	                optionalMembership.get().getEndDate());
	    } else {
	        log.info("No membership found for userId={} and role={}", user.getId(), user.getRole());
	    }
	    
	    response.setMembershipType("NONE");
	    response.setMembershipStatus("INACTIVE");
	    response.setMessage("No active or trial membership found. Please subscribe.");

	    if (!optionalMembership.isPresent()) {
	        return;
	    }

	    UserMembership membership = optionalMembership.get();
	    LocalDate today = LocalDate.now();

	    if (membership.getEndDate() == null) {
	        response.setMembershipType("UNKNOWN");
	        response.setMembershipStatus("INACTIVE");
	        response.setMessage("No valid membership end date found.");
	        return;
	    }

	    boolean isFreeTrial = membership.isFreeTrial();
	    LocalDate endDate = membership.getEndDate();

	    response.setMembershipType(isFreeTrial ? "FREE_TRIAL" : "PAID");
	    response.setMembershipEndDate(endDate);

	    if (endDate.isAfter(today)) {
	        response.setMembershipStatus("ACTIVE");
	        response.setMessage(isFreeTrial
	                ? "User is currently on a free trial until " + endDate
	                : "User has an active paid membership until " + endDate);
	    } else {
	        response.setMembershipStatus("EXPIRED");
	        response.setMessage("Membership expired on " + endDate + ". Please renew to continue premium benefits.");
	    }
	}





	/* ---------- build composite response ---------- */
	private UserResponse buildUserResponse(User u, String token) {
		UserResponse res = new UserResponse(u.getId(), u.getUsername(), u.getMobileNo(), u.getRole(), token);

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
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("error", msg, null));
	}

	private ResponseEntity<ApiResponse> conflict(String msg) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse("error", msg, null));
	}

	private ResponseEntity<ApiResponse> ok(String msg) {
		return ResponseEntity.ok(new ApiResponse("success", msg, null));
	}

	private ResponseEntity<ApiResponse> serverError(Exception ex) {
		return serverError(ex.getMessage());
	}

	private ResponseEntity<ApiResponse> serverError(String msg) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse("error", msg, null));
	}
}
