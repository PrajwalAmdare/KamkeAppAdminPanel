package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.DTOs.CodeReportDTO;
import com.KAMKEAPP.DTOs.ConsultancyDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.InstallationWorkDTO;
import com.KAMKEAPP.DTOs.MemberDetailDTO;
import com.KAMKEAPP.DTOs.MembershipDTO;
import com.KAMKEAPP.DTOs.PageResponseDTO;
import com.KAMKEAPP.DTOs.PartnerMemberDTO;
import com.KAMKEAPP.DTOs.PartnerOverviewStatsDTO;
import com.KAMKEAPP.DTOs.PartnerSettingsDTO;
import com.KAMKEAPP.DTOs.PayoutBankAccountResponseDTO;
import com.KAMKEAPP.DTOs.RepairingWorkDTO;
import com.KAMKEAPP.DTOs.RevenueReportDTO;
import com.KAMKEAPP.DTOs.ServiceSummaryDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.TypeOfProfessionDTO;
import com.KAMKEAPP.DTOs.WithdrawalItemDTO;
import com.KAMKEAPP.DTOs.WorkIsForDTO;
import com.KAMKEAPP.model.AuditLog;
import com.KAMKEAPP.model.Banner;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Consultancy;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Expertise;
import com.KAMKEAPP.model.InstallationWork;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.MemberShip;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.PayoutBankAccount;
import com.KAMKEAPP.model.PayoutBankAccountStatus;
import com.KAMKEAPP.model.PushNotificationCampaign;
import com.KAMKEAPP.model.Qualification;
import com.KAMKEAPP.model.RepairingWork;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerType;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.TypeOfProfession;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.UserMembership;
import com.KAMKEAPP.model.WithdrawalRequest;
import com.KAMKEAPP.model.WithdrawalStatus;
import com.KAMKEAPP.model.WorkIsFor;
import com.KAMKEAPP.repo.BookingRepo;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.NotificationRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.QuoteRequestRepository;
import com.KAMKEAPP.repo.SellerAnalyticsEventRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.ServiceProviderAnalyticsRepo;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.repo.TypeOfProfessionRepository;
import com.KAMKEAPP.repo.UserMembershipRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WithdrawalRequestRepository;
import com.KAMKEAPP.securityConfig.AdminMfaWebConfiguration;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.securityConfig.SecurityConfiguration;
import com.KAMKEAPP.service.AccountDeletionService;
import com.KAMKEAPP.service.AdminNotificationService;
import com.KAMKEAPP.service.AdminPartnerService;
import com.KAMKEAPP.service.AuditLogService;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.PayoutBankAccountService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.service.WalletService;
import com.KAMKEAPP.util.AppExceptionsHandler;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        AdminController.class,
        AdminPartnerController.class,
        AdminReportController.class
})
@Import({ SecurityConfiguration.class, AdminMfaWebConfiguration.class, AppExceptionsHandler.class })
class AdminPanelAllApisTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private JwtUtil jwtUtil;
    @MockBean
    private CustomerService customerService;
    @MockBean
    private ManufacturerService manufacturerService;
    @MockBean
    private SellerService sellerService;
    @MockBean
    private ServiceProviderService serviceProviderService;
    @MockBean
    private UserService userService;
    @MockBean
    private TypeOfProfessionRepository typeOfProfessionRepository;
    @MockBean
    private MembershipPlanRepository planRepo;
    @MockBean
    private SellerProductRepository sellerProductRepository;
    @MockBean
    private ServiceProviderRepository serviceProviderRepository;
    @MockBean
    private ProductInfoTemplateRepository productInfoTemplateRepository;
    @MockBean
    private ServiceRepository serviceRepository;
    @MockBean
    private BookingRepo bookingRepository;
    @MockBean
    private QuoteRequestRepository quoteRequestRepository;
    @MockBean
    private SellerAnalyticsEventRepository sellerAnalyticsEventRepository;
    @MockBean
    private ServiceProviderAnalyticsRepo serviceProviderAnalyticsEventRepository;
    @MockBean
    private FileStorageService fileStorageService;
    @MockBean
    private WithdrawalRequestRepository withdrawalRequestRepository;
    @MockBean
    private WalletService walletService;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private UserMembershipRepository userMembershipRepository;
    @MockBean
    private AdminNotificationService adminNotificationService;
    @MockBean
    private BrandRepository brandRepository;
    @MockBean
    private AccountDeletionService accountDeletionService;
    @MockBean
    private AdminPartnerService adminPartnerService;
    @MockBean
    private AuditLogService auditLogService;
    @MockBean
    private PayoutBankAccountService payoutBankAccountService;
    @MockBean
    private NotificationRepository notificationRepository;

    // ---------------------------------------------------------
    // 1. Security, RBAC, CSRF, and Public Endpoint Checks
    // ---------------------------------------------------------

    @Test
    void unauthenticatedRequestsToProtectedAdminEndpointsReturn401() throws Exception {
        mvc.perform(get("/api/admin/getStatusCountsOnDashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/partner/overview-stats")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/reports/members-summary")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void nonAdminRoleForbiddenOnAdminEndpoints() throws Exception {
        mvc.perform(get("/api/admin/getAllCustomers")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/partner/members")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/reports/revenue")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void stateChangingAdminPostWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/api/admin/updateSellerStatus").param("id", "1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void permitAllAdminEndpointsAccessibleWithoutLogin() throws Exception {
        when(planRepo.findAll()).thenReturn(Collections.emptyList());
        when(userService.findAll()).thenReturn(Collections.emptyList());
        when(userService.getAllQualifications()).thenReturn(Collections.emptyList());
        when(userService.getAllSellerTypes()).thenReturn(Collections.emptyList());
        when(userService.getAllTypeOfProfession()).thenReturn(Collections.emptyList());
        when(userService.getAllServiceOrConsultantFor()).thenReturn(Collections.emptyList());
        TypeOfProfession p = new TypeOfProfession();
        p.setId(1L);
        p.setTypeOfProfession("Technician");
        ServiceOrConsultantFor svc = new ServiceOrConsultantFor();
        svc.setId(2L);
        svc.setProviderFor("Electrician");
        svc.setTypeOfProfession(p);
        svc.setSkills(Collections.emptyList());
        svc.setExpertise(Collections.emptyList());
        svc.setSpRegistration(Collections.emptyList());
        when(userService.findByTypeOfProfessionId(1L)).thenReturn(Collections.singletonList(svc));
        when(userService.getAllForProfessionWorkIsFor("Plumber")).thenReturn(Collections.emptyList());
        when(userService.getAllForProfessionInstallmentWork("Plumber")).thenReturn(Collections.emptyList());
        when(userService.getAllForProfessionRepairingWork("Plumber")).thenReturn(Collections.emptyList());
        when(userService.getAllForProfessionConsultancy("Plumber")).thenReturn(Collections.emptyList());

        mvc.perform(get("/api/admin/getAllMembershipPlansByPlanFor")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllMembershipsPlansByPlanFor")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllBannerImages")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getQualification")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getSellerType")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllTypeOfProfession")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllServiceOrConsultantFor")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllServiceOrConsultantForByProfession/1")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getworkIsForbyProviderFor/Plumber")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getInstallmentWorkbyProviderFor/Plumber")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getRepairingWorkbyProviderFor/Plumber")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getConsultancybyProviderFor/Plumber")).andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 2. AdminController: Withdrawals & Membership Plans
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminWithdrawalsAndPlansEndpointsWork() throws Exception {
        WithdrawalRequest req = new WithdrawalRequest(10L, 250.0);
        req.setId(5L);
        when(withdrawalRequestRepository.findAll()).thenReturn(Collections.singletonList(req));
        when(withdrawalRequestRepository.findById(5L)).thenReturn(Optional.of(req));
        when(withdrawalRequestRepository.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(get("/api/admin/getAllWithdrawalRequests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(post("/api/admin/updateWithdrawalRequestStatus")
                        .with(csrf()).param("id", "5").param("status", "APPROVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(post("/api/admin/updateWithdrawalRequestStatus")
                        .with(csrf()).param("id", "5").param("status", "REJECTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(post("/api/admin/updateWithdrawalRequestStatus")
                        .with(csrf()).param("id", "99").param("status", "APPROVED"))
                .andExpect(status().isNotFound());

        MembershipPlan plan = new MembershipPlan();
        plan.setId(56L);
        plan.setPlanFor("SELLER");
        plan.setPlanName("Active Membership");
        plan.setPrice(150.0);
        plan.setDurationInDays(30);
        when(userService.getAllPlans()).thenReturn(Collections.singletonList(plan));
        when(userService.getPlanById(56L)).thenReturn(plan);
        when(userService.deletePlan(56L)).thenReturn(true);
        when(userService.deletePlan(999L)).thenReturn(false);
        when(userService.deletePlan(77L)).thenThrow(new IllegalStateException("Plan is referenced by active memberships"));

        mvc.perform(get("/api/admin/getAllMembershipPlans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(post("/api/admin/saveOrUpdateMembershipPlan").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"planFor\":\"SELLER\",\"planName\":\"Active Membership\",\"price\":150.0,\"durationInDays\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Membership plan saved successfully."));

        mvc.perform(post("/api/admin/saveOrUpdateMembershipPlan").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":56,\"planFor\":\"ALL\",\"planName\":\"Updated\",\"price\":199.0,\"durationInDays\":30}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Membership plan updated successfully."));

        doThrow(new IllegalArgumentException("Membership plan not found with id: 999"))
                .when(userService).updatePlan(eq(999L), any(MembershipPlan.class));
        mvc.perform(post("/api/admin/saveOrUpdateMembershipPlan").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":999,\"planFor\":\"SELLER\",\"planName\":\"Active Membership\",\"price\":199.0,\"durationInDays\":30}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"));

        mvc.perform(get("/api/admin/getMembershipPlanById/56"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(56));

        mvc.perform(delete("/api/admin/deleteMembershipPlanById/56").with(csrf())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteMembershipPlanById/999").with(csrf())).andExpect(status().isNotFound());
        mvc.perform(delete("/api/admin/deleteMembershipPlanById/77").with(csrf())).andExpect(status().isConflict());
    }

    // ---------------------------------------------------------
    // 3. AdminController: Users, Status, Deletes, Dashboard
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void userManagementAndDashboardEndpointsWork() throws Exception {
        Customer c = new Customer();
        c.setId(1L);
        c.setName("Cust");
        Seller s = new Seller();
        s.setId(2L);
        s.setName("Sell");
        Manufacturer m = new Manufacturer();
        m.setId(3L);
        m.setName("Mfg");
        ServiceProvider sp = new ServiceProvider();
        sp.setId(4L);
        sp.setUsername("sp1");
        sp.setName("Prov");

        when(customerService.getAllCustomers()).thenReturn(Collections.singletonList(c));
        when(serviceProviderService.getAllServiceProviders()).thenReturn(Collections.singletonList(sp));
        when(sellerService.getAllSellers()).thenReturn(Collections.singletonList(s));
        when(manufacturerService.getAllManufacturers()).thenReturn(Collections.singletonList(m));

        when(sellerService.findByFlagOrderByCreatedAtDesc(true)).thenReturn(Collections.singletonList(s));
        when(sellerService.findByFlagOrderByCreatedAtDesc(false)).thenReturn(Collections.singletonList(s));
        when(manufacturerService.findByFlagOrderByCreatedAtDesc(true)).thenReturn(Collections.singletonList(m));
        when(manufacturerService.findByFlagOrderByCreatedAtDesc(false)).thenReturn(Collections.singletonList(m));
        when(serviceProviderService.findByFlagOrderByCreatedAtDesc(true)).thenReturn(Collections.singletonList(sp));
        when(serviceProviderService.findByFlagOrderByCreatedAtDesc(false)).thenReturn(Collections.singletonList(sp));

        mvc.perform(get("/api/admin/getAllCustomers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getAllServiceProviders")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getAllSellers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getAllManufacturers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getVerifiedSellers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getUnverifiedSellers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getVerifiedManufacturers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getUnverifiedManufacturers")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getVerifiedServiceProviders")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/admin/getUnverifiedServiceProviders")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));

        when(serviceProviderService.findById(4L)).thenReturn(Optional.of(sp));
        when(sellerService.findById(2L)).thenReturn(Optional.of(s));
        when(manufacturerService.findById(3L)).thenReturn(Optional.of(m));

        mvc.perform(post("/api/admin/updateServiceProviderStatus").with(csrf()).param("id", "4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(post("/api/admin/updateSellerStatus").with(csrf()).param("id", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(post("/api/admin/updateManufacturerStatus").with(csrf()).param("id", "3"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));

        doNothing().when(accountDeletionService).deleteSeller(2L);
        doNothing().when(accountDeletionService).deleteManufacturer(3L);
        doNothing().when(accountDeletionService).deleteCustomer(1L);
        doNothing().when(accountDeletionService).deleteProvider(4L);
        doThrow(new NoSuchElementException("missing")).when(accountDeletionService).deleteCustomer(999L);

        mvc.perform(delete("/api/admin/deleteSeller/2").with(csrf())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteManufacturer/3").with(csrf())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteCustomer/1").with(csrf())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteProvider/4").with(csrf())).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteCustomer/999").with(csrf())).andExpect(status().isNotFound());

        when(customerService.count()).thenReturn(10L);
        when(serviceProviderService.count()).thenReturn(20L);
        when(serviceProviderService.countByFlag(true)).thenReturn(15L);
        when(sellerService.count()).thenReturn(8L);
        when(sellerService.countByFlag(true)).thenReturn(6L);
        when(manufacturerService.count()).thenReturn(5L);
        when(manufacturerService.countByFlag(true)).thenReturn(4L);

        mvc.perform(get("/api/admin/getStatusCountsOnDashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCustomer").value(10))
                .andExpect(jsonPath("$.data.activeServiceProviders").value(15))
                .andExpect(jsonPath("$.data.inactiveServiceProviders").value(5));
    }

    // ---------------------------------------------------------
    // 4. AdminController: Banners & Master Data Endpoints
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void bannerEndpointsWork() throws Exception {
        MockMultipartFile bannerImg = new MockMultipartFile("image", "banner.png", "image/png", "png".getBytes());
        when(fileStorageService.generateUniqueFilename(anyString(), eq("Banner"))).thenReturn("Banner_1.png");
        when(fileStorageService.storeFile(any(), eq("Banner_1.png"))).thenReturn("Banner_1.png");
        when(userService.existsById(10L)).thenReturn(true);
        Banner b = new Banner();
        b.setId(10L);
        b.setImage("Banner_1.png");
        when(userService.findBannerImageById(10L)).thenReturn(b);

        mvc.perform(multipart("/api/admin/saveBannerImage").file(bannerImg).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
        mvc.perform(delete("/api/admin/deleteBannerImage").with(csrf()).param("id", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void qualificationAndSellerTypeEndpointsWork() throws Exception {
        Qualification q = new Qualification();
        q.setId(1L);
        q.setQualificationName("B.Tech");
        when(userService.saveQualification(any())).thenReturn(q);
        mvc.perform(post("/api/admin/saveQualification").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"qualificationName\":\"B.Tech\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(delete("/api/admin/deleteQualification/1").with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));

        SellerType st = new SellerType();
        st.setId(1L);
        st.setSellerType("Retailer");
        when(userService.saveSellerType(any())).thenReturn(st);
        mvc.perform(post("/api/admin/saveSellerType").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"sellerType\":\"Retailer\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(delete("/api/admin/deleteSellerType/1").with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveTypeOfProfessionWorks() throws Exception {
        TypeOfProfession top = new TypeOfProfession();
        top.setId(1L);
        top.setTypeOfProfession("Technician");
        when(userService.saveTypeOfProfession(any())).thenReturn(top);

        mvc.perform(post("/api/admin/saveTypeOfProfession").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"typeOfProfession\":\"Technician\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTypeOfProfessionAndServiceOrConsultantForWork() throws Exception {
        TypeOfProfession top = new TypeOfProfession();
        top.setId(1L);
        top.setTypeOfProfession("Technician");
        when(typeOfProfessionRepository.findById(1L)).thenReturn(Optional.of(top));

        mvc.perform(delete("/api/admin/deleteTypeOfProfessionById/1").with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));

        MockMultipartFile serviceImg = new MockMultipartFile("image", "svc.jpg", "image/jpeg", "jpg".getBytes());
        ServiceOrConsultantFor soc = new ServiceOrConsultantFor();
        soc.setId(2L);
        soc.setProviderFor("Electrician");
        soc.setTypeOfProfession(top);
        when(fileStorageService.generateUniqueFilename(anyString(), eq("Provider"))).thenReturn("Provider_1.jpg");
        when(fileStorageService.storeFile(any(), eq("Provider_1.jpg"))).thenReturn("Provider_1.jpg");
        when(userService.saveServiceOrConsultantFor(any())).thenReturn(soc);

        mvc.perform(multipart("/api/admin/saveServiceOrConsultantFor").file(serviceImg)
                        .param("serviceOrConsultantFor", "Electrician")
                        .param("typeOfProfessionId", "1")
                        .with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
        mvc.perform(delete("/api/admin/deleteServiceOrConsultantForById/2").with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveSkillsWorks() throws Exception {
        TypeOfProfession top = new TypeOfProfession();
        top.setId(1L);
        ServiceOrConsultantFor soc = new ServiceOrConsultantFor();
        soc.setId(2L);
        when(userService.findTypeOfProfessionById(1L)).thenReturn(top);
        when(userService.findServiceOrConsultantForById(2L)).thenReturn(soc);
        Skills skillEntity = new Skills();
        skillEntity.setId(1L);
        when(userService.saveSkill(any())).thenReturn(skillEntity);
        mvc.perform(post("/api/admin/saveSkills").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"skillName\":\"Wiring\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveExpertiseWorks() throws Exception {
        TypeOfProfession top = new TypeOfProfession();
        top.setId(1L);
        ServiceOrConsultantFor soc = new ServiceOrConsultantFor();
        soc.setId(2L);
        when(userService.findTypeOfProfessionById(1L)).thenReturn(top);
        when(userService.findServiceOrConsultantForById(2L)).thenReturn(soc);
        Expertise expEntity = new Expertise();
        expEntity.setId(1L);
        when(userService.saveExpertise(any())).thenReturn(expEntity);
        mvc.perform(post("/api/admin/saveExpertise").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expertiseName\":\"HV\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveMembershipWorks() throws Exception {
        TypeOfProfession top = new TypeOfProfession();
        top.setId(1L);
        ServiceOrConsultantFor soc = new ServiceOrConsultantFor();
        soc.setId(2L);
        when(userService.findTypeOfProfessionById(1L)).thenReturn(top);
        when(userService.findServiceOrConsultantForById(2L)).thenReturn(soc);
        MemberShip memberEntity = new MemberShip();
        memberEntity.setId(1L);
        when(userService.saveMembership(any())).thenReturn(memberEntity);
        mvc.perform(post("/api/admin/saveMembership").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"memberShipName\":\"IEEE\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void masterReadsDeletesAndQuoteWorkItemsWork() throws Exception {
        TypeOfProfession top = new TypeOfProfession();
        top.setId(1L);
        top.setTypeOfProfession("Technician");
        ServiceOrConsultantFor soc = new ServiceOrConsultantFor();
        soc.setId(2L);
        soc.setProviderFor("Electrician");
        soc.setTypeOfProfession(top);
        when(userService.findTypeOfProfessionById(1L)).thenReturn(top);
        when(userService.findServiceOrConsultantForById(2L)).thenReturn(soc);

        Skills skillEntity = new Skills();
        skillEntity.setId(1L);
        skillEntity.setSkillName("Wiring");
        skillEntity.setProviderFor("Electrician");
        skillEntity.setTypeOfProfession(top);
        when(userService.getAllSkills()).thenReturn(Collections.singletonList(new SkillsDTO(skillEntity)));
        when(userService.findByServiceOrConsultantForId(2L)).thenReturn(Collections.emptyList());
        mvc.perform(get("/api/admin/getAllSkills")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getSkillsByService/2")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteSkillById/1").with(csrf())).andExpect(status().isOk());

        Expertise expEntity = new Expertise();
        expEntity.setId(1L);
        expEntity.setExpertiseName("HV");
        expEntity.setProviderFor("Electrician");
        expEntity.setTypeOfProfession(top);
        when(userService.getAllExpertise()).thenReturn(Collections.singletonList(new ExpertiseDTO(expEntity)));
        when(userService.findByServiceId(2L)).thenReturn(Collections.emptyList());
        mvc.perform(get("/api/admin/getAllExpertise")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getExpertiseByService/2")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteExpertiseById/1").with(csrf())).andExpect(status().isOk());

        MemberShip memberEntity = new MemberShip();
        memberEntity.setId(1L);
        memberEntity.setMemberShipName("IEEE");
        memberEntity.setProviderFor("Electrician");
        memberEntity.setTypeOfProfession(top);
        when(userService.getAllMemberShip()).thenReturn(Collections.singletonList(new MembershipDTO(memberEntity)));
        when(userService.getMembershipByServiceId(2L)).thenReturn(Collections.emptyList());
        mvc.perform(get("/api/admin/getAllMemberShip")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/getMembershipByService/2")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteMembershipById/1").with(csrf())).andExpect(status().isOk());

        String workPayload = "{\"workIsForName\":\"Home\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}";
        WorkIsFor workEntity = new WorkIsFor();
        workEntity.setId(1L);
        workEntity.setWorkIsForName("Home");
        workEntity.setProviderFor("Electrician");
        workEntity.setTypeOfProfession(top);
        when(userService.getAllWorkIsFor()).thenReturn(Collections.singletonList(new WorkIsForDTO(workEntity)));
        mvc.perform(post("/api/admin/saveWorkIsFor").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(workPayload))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllWorkIsFor")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteWorkIsForById/1").with(csrf())).andExpect(status().isOk());

        String installPayload = "{\"installationWorkName\":\"Panel\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}";
        InstallationWork installEntity = new InstallationWork();
        installEntity.setId(1L);
        installEntity.setInstallationWorkName("Panel");
        installEntity.setProviderFor("Electrician");
        installEntity.setTypeOfProfession(top);
        when(userService.getAllInstallmentWork()).thenReturn(Collections.singletonList(new InstallationWorkDTO(installEntity)));
        mvc.perform(post("/api/admin/saveInstallationWork").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(installPayload))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllInstallmentWork")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteInstallmentWorkById/1").with(csrf())).andExpect(status().isOk());

        String repairPayload = "{\"repairingWorkName\":\"Switch\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}";
        RepairingWork repairEntity = new RepairingWork();
        repairEntity.setId(1L);
        repairEntity.setRepairingWorkName("Switch");
        repairEntity.setProviderFor("Electrician");
        repairEntity.setTypeOfProfession(top);
        when(userService.getAllRepairingWork()).thenReturn(Collections.singletonList(new RepairingWorkDTO(repairEntity)));
        mvc.perform(post("/api/admin/saveRepairingWork").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(repairPayload))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllRepairingWork")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteRepairingWorkById/1").with(csrf())).andExpect(status().isOk());

        String consultPayload = "{\"consultancyName\":\"Audit\",\"providerFor\":\"Electrician\",\"typeOfProfession\":{\"id\":1},\"service\":{\"id\":2}}";
        Consultancy consultEntity = new Consultancy();
        consultEntity.setId(1L);
        consultEntity.setConsultancyName("Audit");
        consultEntity.setProviderFor("Electrician");
        consultEntity.setTypeOfProfession(top);
        when(userService.getAllConsultancy()).thenReturn(Collections.singletonList(new ConsultancyDTO(consultEntity)));
        mvc.perform(post("/api/admin/saveConsultancy").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(consultPayload))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/getAllConsultancy")).andExpect(status().isOk());
        mvc.perform(delete("/api/admin/deleteConsultancyById/1").with(csrf())).andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 5. AdminController: Analytics, Push, Referral, Services
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void analyticsPushReferralAndListedServicesWork() throws Exception {
        when(serviceProviderRepository.countProvidersByService())
                .thenReturn(Collections.singletonList(new Object[] { "Plumber", 7L }));
        Brand brand = new Brand();
        brand.setBrandName("Bosch");
        when(brandRepository.findAll()).thenReturn(Collections.singletonList(brand));
        when(sellerProductRepository.countSellersByBrand())
                .thenReturn(Collections.singletonList(new Object[] { "Bosch", 3L }));

        Map<String, Integer> delivery = new HashMap<>();
        delivery.put("totalDevices", 2);
        delivery.put("sentDevices", 2);
        delivery.put("failedDevices", 0);
        when(adminNotificationService.send("ALL", "Notice", "Hello")).thenReturn(delivery);

        User referred = new User();
        referred.setId(9L);
        referred.setUsername("ref1");
        referred.setRole(Role.SELLER);
        when(userRepository.findByReferredByCode("KAMKEADMIN")).thenReturn(Collections.singletonList(referred));
        when(serviceRepository.findAll()).thenReturn(Collections.singletonList(new Service()));

        mvc.perform(get("/api/admin/providerAnalytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].service").value("Plumber"));

        mvc.perform(get("/api/admin/sellerAnalytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalBrands").value(1));

        mvc.perform(post("/api/admin/sendPushNotification").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetAudience\":\"ALL\",\"title\":\"Notice\",\"message\":\"Hello\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        mvc.perform(get("/api/admin/referralReport").param("referralCode", "KAMKEADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].username").value("ref1"));

        mvc.perform(get("/api/admin/listedServices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    // ---------------------------------------------------------
    // 6. AdminPartnerController: All Endpoints + Path Variants
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPartnerControllerEndpointsWork() throws Exception {
        PartnerOverviewStatsDTO stats = new PartnerOverviewStatsDTO(10L, 6L, 4L, 1200.0, 2L, 300.0);
        when(adminPartnerService.getOverviewStats()).thenReturn(stats);
        when(adminPartnerService.getMembers(anyInt(), anyInt(), anyString(), anyString(), any(), anyString(), any(), any(), any()))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(new PartnerMemberDTO()), 1L, 1, 0, 10));
        when(adminPartnerService.getMemberDetail(10L)).thenReturn(new MemberDetailDTO());
        when(adminPartnerService.getDistinctServicesList()).thenReturn(Collections.singletonList("Plumber"));
        when(adminPartnerService.getAllReferralCodes()).thenReturn(Collections.emptyList());
        when(adminPartnerService.getCodeReport(any(), any(), any())).thenReturn(new CodeReportDTO());
        when(adminPartnerService.getCodeReport(any(), any(), any(), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(new CodeReportDTO());
        when(adminPartnerService.getServicesSummary(any(), anyInt(), anyInt()))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(new ServiceSummaryDTO(1L, "Plumber", "Home", 5L, true, null)), 1L, 1, 0, 10));
        when(adminPartnerService.scheduleOrSendPush(any())).thenReturn(new PushNotificationCampaign());
        when(adminPartnerService.getPushCampaigns(anyInt(), anyInt()))
                .thenReturn(new PageResponseDTO<>(Collections.emptyList(), 0L, 0, 0, 10));
        when(adminPartnerService.getRevenueReport(anyString(), any(), any(), anyString()))
                .thenReturn(new RevenueReportDTO());
        when(adminPartnerService.getWithdrawals(anyInt(), anyInt(), anyString(), any()))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(new WithdrawalItemDTO()), 1L, 1, 0, 10));
        when(adminPartnerService.getSettings()).thenReturn(new PartnerSettingsDTO(15.0, 1, 5, 100.0, "KAMKEADMIN"));
        PayoutBankAccount bank = new PayoutBankAccount();
        bank.setId(5L);
        bank.setUserId(10L);
        bank.setAccountNumberLastFour("6789");
        bank.setStatus(PayoutBankAccountStatus.PENDING);
        when(payoutBankAccountService.getByStatus(PayoutBankAccountStatus.PENDING, 0, 20))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(PayoutBankAccountResponseDTO.from(bank)), 1L, 1, 0, 20));
        when(payoutBankAccountService.approve(5L, "user"))
                .thenReturn(PayoutBankAccountResponseDTO.from(bank));
        when(payoutBankAccountService.reject(eq(5L), eq("user"), anyString()))
                .thenReturn(PayoutBankAccountResponseDTO.from(bank));
        when(auditLogService.getAuditLogs(0, 20, null, null))
                .thenReturn(new PageResponseDTO<>(Collections.singletonList(new AuditLog()), 1L, 1, 0, 20));

        mvc.perform(get("/api/admin/partner/overview-stats")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/members")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/member-detail/10")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/services-list")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/all-codes")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/referral-report")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/code-report")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/services")).andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/push").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Hi\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/notifications/send").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Hi\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/push-campaigns")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/notifications/history")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/revenue-report")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/revenue")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/withdrawals")).andExpect(status().isOk());

        // Query param variants (used by JSP)
        mvc.perform(post("/api/admin/partner/withdrawals/retry").with(csrf()).param("id", "10")).andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/withdrawals/reject").with(csrf()).param("id", "10")).andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/withdrawals/approve").with(csrf()).param("id", "10")).andExpect(status().isOk());

        // Bank details
        mvc.perform(get("/api/admin/partner/bank-details")).andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/bank-details/5/approve").with(csrf())).andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/bank-details/5/reject").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Mismatch\"}"))
                .andExpect(status().isOk());

        // Settings
        mvc.perform(get("/api/admin/partner/settings")).andExpect(status().isOk());
        mvc.perform(post("/api/admin/partner/settings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"commissionPercentage\":20.0}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/admin/partner/settings").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"commissionPercentage\":20.0}"))
                .andExpect(status().isOk());

        // Exports & audit logs
        mvc.perform(get("/api/admin/partner/members/export").param("format", "csv")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/members/export").param("format", "xlsx")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/referral-report/export").param("format", "csv")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/revenue/export").param("format", "csv")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/withdrawals/export").param("format", "csv")).andExpect(status().isOk());
        mvc.perform(get("/api/admin/partner/audit-logs")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPartnerWithdrawalRetryPathVariableReturns200() throws Exception {
        mvc.perform(post("/api/admin/partner/withdrawals/10/retry").with(csrf())).andExpect(status().isOk());
        verify(adminPartnerService).retryWithdrawal(10L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPartnerWithdrawalRejectPathVariableReturns200() throws Exception {
        mvc.perform(post("/api/admin/partner/withdrawals/10/reject").with(csrf())).andExpect(status().isOk());
        verify(adminPartnerService).rejectWithdrawal(10L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminPartnerWithdrawalApprovePathVariableReturns200() throws Exception {
        mvc.perform(post("/api/admin/partner/withdrawals/10/approve").with(csrf())).andExpect(status().isOk());
        verify(adminPartnerService).approveWithdrawal(10L);
    }

    // ---------------------------------------------------------
    // 7. AdminReportController: All 4 Endpoints
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminReportControllerEndpointsWork() throws Exception {
        User u = new User();
        u.setId(1L);
        u.setUsername("u1");
        u.setRole(Role.SELLER);
        when(userRepository.findAll()).thenReturn(Collections.singletonList(u));
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(userRepository.findByReferredByCode("REF1")).thenReturn(Collections.singletonList(u));

        UserMembership um = new UserMembership();
        um.setStatus("ACTIVE");
        um.setStartDate(LocalDate.now());
        um.setEndDate(LocalDate.now().plusDays(10));
        MembershipPlan p = new MembershipPlan();
        p.setPrice(150.0);
        um.setPlan(p);
        when(userMembershipRepository.findTopByUserIdAndRoleAndStatusIgnoreCaseOrderByIdDesc(1L, Role.SELLER, "ACTIVE"))
                .thenReturn(Optional.of(um));
        when(userMembershipRepository.findAll()).thenReturn(Collections.singletonList(um));

        mvc.perform(get("/api/admin/reports/members-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.active").value(1));

        mvc.perform(get("/api/admin/reports/referrals/REF1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].username").value("u1"));

        mvc.perform(get("/api/admin/reports/revenue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalRevenue").value(150.0));

        mvc.perform(post("/api/admin/reports/notifications/custom").with(csrf())
                        .param("targetUserId", "1")
                        .param("title", "Test")
                        .param("message", "Hello"))
                .andExpect(status().isOk());
    }
}
