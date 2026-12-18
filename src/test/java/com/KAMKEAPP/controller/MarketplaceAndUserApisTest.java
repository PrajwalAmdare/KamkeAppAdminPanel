package com.KAMKEAPP.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.KAMKEAPP.DTOs.BookingRequestDTO;
import com.KAMKEAPP.DTOs.BookingResponseDTO;
import com.KAMKEAPP.DTOs.CreateBookingDTO;
import com.KAMKEAPP.DTOs.ManufacturerSellerStatsDTO;
import com.KAMKEAPP.DTOs.ProductDTO;
import com.KAMKEAPP.DTOs.QuoteRequestDTO;
import com.KAMKEAPP.DTOs.RequestStatus;
import com.KAMKEAPP.DTOs.SellerFullAnalyticsDTO;
import com.KAMKEAPP.DTOs.ServiceProviderStatsDTO;
import com.KAMKEAPP.model.Booking;
import com.KAMKEAPP.model.BookingStatus;
import com.KAMKEAPP.model.Brand;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Favourite;
import com.KAMKEAPP.model.Manufacturer;
import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerProduct;
import com.KAMKEAPP.model.Service;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.repo.BookingRepo;
import com.KAMKEAPP.repo.BrandRepository;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.FavouriteRepository;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.QuoteRequestRepository;
import com.KAMKEAPP.repo.RatingAndFeedbackRepository;
import com.KAMKEAPP.repo.RecentViewRepository;
import com.KAMKEAPP.repo.SellerProductRepository;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.ServiceProviderAnalyticsRepo;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.ServiceRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.securityConfig.SecurityConfiguration;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.FileStorageService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;
import com.KAMKEAPP.util.AppExceptionsHandler;
import java.util.Collections;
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
        CustomerController.class,
        SellerController.class,
        ManufacturerController.class,
        ServiceProviderController.class,
        ServiceApiController.class,
        ReviewController.class,
        PublicController.class,
        DeepLinkController.class,
        imageController.class
})
@Import({ SecurityConfiguration.class, AppExceptionsHandler.class })
class MarketplaceAndUserApisTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private JwtUtil jwtUtil;
    @MockBean
    private UserRepository userRepository;
    @MockBean
    private BrandRepository brandRepository;
    @MockBean
    private MembershipPlanRepository membershipPlanRepository;
    @MockBean
    private UserService userService;
    @MockBean
    private CustomerService customerService;
    @MockBean
    private ManufacturerService manufacturerService;
    @MockBean
    private SellerService sellerService;
    @MockBean
    private ServiceProviderService serviceProviderService;
    @MockBean
    private ServiceProviderRepository serviceProviderRepository;
    @MockBean
    private ServiceRepository serviceRepository;
    @MockBean
    private FileStorageService fileStorageService;
    @MockBean
    private BookingRepo bookingRepository;
    @MockBean
    private QuoteRequestRepository quoteRequestRepository;
    @MockBean
    private RecentViewRepository recentViewRepository;
    @MockBean
    private RatingAndFeedbackRepository ratingAndFeedbackRepository;
    @MockBean
    private FavouriteRepository favouriteRepository;
    @MockBean
    private CustomerRepository customerRepository;
    @MockBean
    private SellerRepository sellerRepository;
    @MockBean
    private ExpertiseRepository expertiseRepository;
    @MockBean
    private SellerProductRepository sellerProductRepository;
    @MockBean
    private ManufacturerRepository manufacturerRepository;
    @MockBean
    private ProductInfoTemplateRepository productInfoTemplateRepository;
    @MockBean
    private ServiceProviderAnalyticsRepo serviceProviderAnalyticsRepo;

    // ---------------------------------------------------------
    // 1. Security / Public / DeepLink / Image Endpoints
    // ---------------------------------------------------------

    @Test
    void unauthenticatedSecurityAndPublicEndpoints() throws Exception {
        when(manufacturerService.getAllBrands()).thenReturn(Collections.emptyList());
        when(sellerService.getSellerProductCategories()).thenReturn(Collections.singletonList("Electrical"));

        // PermitAll endpoints
        mvc.perform(get("/r/PARTNER123"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("PARTNER123")));
        mvc.perform(get("/api/manufacturer/getAllBrands")).andExpect(status().isOk());
        mvc.perform(get("/api/seller/getSellerProductCategories")).andExpect(status().isOk());

        // Protected endpoints reject unauthenticated callers with 401
        mvc.perform(get("/api/customer/serviceCategories")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/seller/getAllSellerProducts")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/manufacturer/getProductsByUsername/mfg1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/service-provider/getAllServiceProviders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/services/getAllServices")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/reviews/byProvider/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void authenticatedImageAndMissingPublicControllerEndpoints() throws Exception {
        mvc.perform(get("/downloadFile/nonexistent.png")).andExpect(status().isNotFound());
        mvc.perform(get("/images/nonexistent.png")).andExpect(status().isNotFound());
        // PublicController has @RequestMapping("/api/public") with zero handler methods
        mvc.perform(get("/api/public")).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------
    // 2. CustomerController (/api/customer/**)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void customerServicesQuotesBookingsAndEngagementWork() throws Exception {
        ServiceProvider sp = new ServiceProvider();
        sp.setId(4L);
        sp.setName("Prov");
        when(serviceProviderRepository.findById(4L)).thenReturn(Optional.of(sp));
        when(serviceRepository.findByServiceProviderIdAndProviderFor(4L, "Plumber")).thenReturn(Optional.empty());
        when(serviceRepository.save(any(Service.class))).thenAnswer(inv -> inv.getArgument(0));

        mvc.perform(post("/api/customer/saveService")
                        .param("providerFor", "Plumber")
                        .param("experiance", "5 years")
                        .param("qualification", "ITI")
                        .param("spRegMembership", "Reg1")
                        .param("providerRange", "10km")
                        .param("visitCharge", "200")
                        .param("skills", "Pipe")
                        .param("expertise", "Leak")
                        .param("serviceProviderId", "4")
                        .param("about", "Experienced plumber"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        when(serviceRepository.findById(10L)).thenReturn(Optional.of(new Service()));
        mvc.perform(delete("/api/customer/deleteServiceById/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        when(customerService.getServiceProvidersByProviderFor(eq("Plumber"), anyDouble(), anyDouble(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(customerService.getServicesByProviderUsername("sp1")).thenReturn(Collections.emptyList());
        when(customerService.getDistinctServiceCategories()).thenReturn(Collections.singletonList("Home"));
        when(customerService.getCategoriesByServiceCategory("Home")).thenReturn(Collections.singletonList("Plumbing"));
        when(customerService.getSubCategoriesByCategory("Plumbing")).thenReturn(Collections.singletonList("Taps"));

        mvc.perform(get("/api/customer/getServiceProvidersByProviderFor")
                        .param("providerFor", "Plumber").param("latitude", "18.5").param("longitude", "73.8"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/getServiceByProviderUsername/sp1")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/serviceCategories")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/categories/Home")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/subCategories/Plumbing")).andExpect(status().isOk());

        QuoteRequestDTO qDto = new QuoteRequestDTO();
        qDto.setId(5L);
        when(customerService.createRequest(any())).thenReturn(qDto);
        when(customerService.updateProviderQuote(eq(5L), any())).thenReturn(qDto);
        when(customerService.updateRequestStatus(5L, RequestStatus.ACCEPTED)).thenReturn(qDto);
        when(customerService.getRequestsByCustomer(1L)).thenReturn(Collections.emptyList());
        when(customerService.getRequestsByProvider(4L)).thenReturn(Collections.emptyList());

        mvc.perform(post("/api/customer/createQuoteRequest")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"customerId\":1}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/customer/addProviderQuote/5")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"providerQuotedPrice\":500.0}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/customer/updateRequestStatus/5").param("status", "ACCEPTED"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/getRequestsByCustomer/1")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/getRequestsByProvider/4")).andExpect(status().isOk());

        Booking booking = new Booking();
        booking.setId(8L);
        booking.setStatus(BookingStatus.PENDING);
        when(customerService.createBooking(any(BookingRequestDTO.class))).thenReturn(booking);
        when(customerService.mapToBookingResponseDTO(any(Booking.class))).thenReturn(new CreateBookingDTO());
        when(customerService.getBookingsByCustomerId(1L)).thenReturn(Collections.emptyList());
        when(customerService.getBookingsByProviderId(4L)).thenReturn(Collections.emptyList());
        when(customerService.updateBookingStatus(eq(8L), any(BookingStatus.class))).thenReturn(booking);

        mvc.perform(post("/api/customer/createBooking")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"customerId\":1,\"providerId\":4}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/getBookingByCustomerId/1")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/getBookingByProviderId/4")).andExpect(status().isOk());
        mvc.perform(put("/api/customer/updateBookingStatusById/8").param("status", "CONFIRMED"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/customer/booking/cancel/8")).andExpect(status().isOk());

        Customer cust = new Customer();
        cust.setId(1L);
        Seller seller = new Seller();
        seller.setId(2L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(cust));
        when(sellerRepository.findById(2L)).thenReturn(Optional.of(seller));

        mvc.perform(post("/api/customer/recent-views/provider/4").param("customerId", "1")).andExpect(status().isOk());
        mvc.perform(post("/api/customer/recent-views/seller/2").param("customerId", "1")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/recent-views").param("customerId", "1")).andExpect(status().isOk());

        mvc.perform(post("/api/customer/rating")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"providerId\":4,\"rating\":5,\"feedback\":\"Great\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/customer/addReview")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"sellerId\":2,\"rating\":4,\"feedback\":\"Good\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/rating/provider/4")).andExpect(status().isOk());
        mvc.perform(get("/api/customer/rating/seller/2")).andExpect(status().isOk());

        when(favouriteRepository.findTopByCustomerIdAndServiceProviderId(1L, 4L)).thenReturn(null);
        when(favouriteRepository.findByCustomerIdOrderByCreatedAtDesc(1L)).thenReturn(Collections.singletonList(new Favourite()));
        mvc.perform(post("/api/customer/favourite/toggle").param("customerId", "1").param("providerId", "4"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/customer/favourites").param("customerId", "1")).andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 3. SellerController (/api/seller/**)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "SELLER")
    void sellerEndpointsWork() throws Exception {
        SellerProduct sp = new SellerProduct();
        sp.setId(3L);
        sp.setProductName("Pipe");
        when(ratingAndFeedbackRepository.findBySellerId(2L)).thenReturn(Collections.emptyList());
        when(sellerService.saveSellerProducts(any(), eq("seller1"))).thenReturn(Collections.singletonList(sp));
        when(sellerService.getAllSellerProducts()).thenReturn(Collections.singletonList(sp));
        when(sellerProductRepository.findBySellerId(2L)).thenReturn(Collections.singletonList(sp));
        when(sellerService.getAllSellersWithProducts()).thenReturn(Collections.singletonList(new ProductDTO()));
        when(sellerService.getProductsWithSellerByBrand(eq("Bosch"), anyDouble(), anyDouble(), any()))
                .thenReturn(Collections.singletonList(new ProductDTO()));
        when(sellerService.getProductsWithSellerByCategory(eq("Tools"), anyDouble(), anyDouble(), any()))
                .thenReturn(Collections.singletonList(new ProductDTO()));
        when(sellerService.getSellerProductById(3L)).thenReturn(sp);
        when(sellerService.updateSellerProduct(eq(3L), any())).thenReturn(sp);
        when(sellerService.deleteSellerProduct(3L)).thenReturn(true);
        when(sellerService.getTopViewedProducts(2L, 1)).thenReturn(Collections.singletonList(sp));
        when(sellerService.getSellerFullAnalytics(2L, 1)).thenReturn(new SellerFullAnalyticsDTO());

        mvc.perform(get("/api/seller/myRatings/2")).andExpect(status().isOk());
        mvc.perform(get("/api/seller/getReviewsBySeller/2")).andExpect(status().isOk());
        mvc.perform(post("/api/seller/saveSellerProductsBySellerUsername/seller1")
                        .contentType(MediaType.APPLICATION_JSON).content("[{\"productName\":\"Pipe\"}]"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/seller/getAllSellerProducts")).andExpect(status().isOk());
        mvc.perform(get("/api/seller/getProductsBySellerId/2")).andExpect(status().isOk());
        mvc.perform(get("/api/seller/productsInfoWithAllSeller")).andExpect(status().isOk());
        mvc.perform(get("/api/seller/productsInfoWithAllSellerByBrand/Bosch")
                        .param("latitude", "18.5").param("longitude", "73.8"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/seller/productsInfoWithAllSellerByCategory/Tools")
                        .param("latitude", "18.5").param("longitude", "73.8"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/seller/getSellerProductById/3")).andExpect(status().isOk());
        mvc.perform(put("/api/seller/updateSellerProduct/3")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"productName\":\"Pipe Updated\"}"))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/seller/deleteSellerProduct/3")).andExpect(status().isOk());
        mvc.perform(post("/api/seller/2/view").param("productId", "3").param("customerId", "1"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/seller/2/searchAppearance").param("customerId", "1"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/seller/getSellerFullAnalytics/2")).andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 4. ManufacturerController (/api/manufacturer/**)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(roles = "MANUFACTURER")
    void manufacturerEndpointsWork() throws Exception {
        MockMultipartFile logo = new MockMultipartFile("brandLogo", "logo.png", "image/png", "png".getBytes());
        when(fileStorageService.generateUniqueFilename(anyString(), eq("brand"))).thenReturn("brand_1.png");
        when(fileStorageService.storeFile(any(), eq("brand_1.png"))).thenReturn("brand_1.png");
        Brand b = new Brand("mfg1", "Apex", "brand_1.png", "Desc", "Seller");
        b.setId(5L);
        when(manufacturerService.getBrandsByUsername("mfg1")).thenReturn(Collections.singletonList(b));
        when(manufacturerService.getBrandById(5L)).thenReturn(Optional.of(b));
        when(manufacturerRepository.findByUsername("mfg1")).thenReturn(Optional.of(new Manufacturer()));
        when(productInfoTemplateRepository.findByBrandNameAndUsername("Apex", "mfg1"))
                .thenReturn(Collections.singletonList(new ProductInfoTemplate()));
        when(productInfoTemplateRepository.findByBrandName("Apex"))
                .thenReturn(Collections.singletonList(new ProductInfoTemplate()));
        when(productInfoTemplateRepository.findByUsername("mfg1"))
                .thenReturn(Collections.singletonList(new ProductInfoTemplate()));
        when(manufacturerService.deleteProductById(9L)).thenReturn(true);
        when(manufacturerService.getManufacturerSellerStats("mfg1"))
                .thenReturn(new ManufacturerSellerStatsDTO(0L, Collections.emptyMap(), "AreaA", "AreaB"));

        mvc.perform(multipart("/api/manufacturer/saveBrand/mfg1").file(logo)
                        .param("brandName", "Apex").param("brandDescription", "Desc"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/manufacturer/getBrandsByUsername/mfg1")).andExpect(status().isOk());
        mvc.perform(delete("/api/manufacturer/deleteBrand/5")).andExpect(status().isOk());

        MockMultipartFile excel = new MockMultipartFile("file", "products.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx".getBytes());
        mvc.perform(multipart("/api/manufacturer/uploadProductInfoTemplate").file(excel).param("username", "mfg1"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/manufacturer/downloadProductInfoTemplateByUsername/mfg1")).andExpect(status().isOk());
        mvc.perform(get("/api/manufacturer/getProductsByBrandAndUsername/Apex/mfg1")).andExpect(status().isOk());
        mvc.perform(get("/api/manufacturer/getProductsByBrandName/Apex")).andExpect(status().isOk());
        mvc.perform(get("/api/manufacturer/getProductsByUsername/mfg1")).andExpect(status().isOk());
        mvc.perform(delete("/api/manufacturer/deleteProduct/9")).andExpect(status().isOk());
        mvc.perform(get("/api/manufacturer/manufacturer-stats/mfg1")).andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // 5. ServiceProviderController & ServiceApiController & ReviewController
    // ---------------------------------------------------------

    @Test
    @WithMockUser(authorities = { "SERVICE_PROVIDER", "ROLE_SERVICE_PROVIDER" })
    void serviceProviderAndServiceApiEndpointsWork() throws Exception {
        ServiceProvider sp = new ServiceProvider();
        sp.setId(4L);
        sp.setUsername("sp1");
        when(serviceProviderService.getAllServiceProviders()).thenReturn(Collections.singletonList(sp));
        when(serviceProviderService.getStatsForProvider("sp1")).thenReturn(new ServiceProviderStatsDTO(1L, 2L, 3L));
        doNothing().when(serviceProviderService).createAnalyticsEvent("sp1", "PROFILE_VIEW");
        when(ratingAndFeedbackRepository.findByServiceProviderId(4L)).thenReturn(Collections.emptyList());

        mvc.perform(get("/api/service-provider/getAllServiceProviders")).andExpect(status().isOk());
        mvc.perform(get("/api/service-provider/GetServiceProviderStateByUsername/sp1")).andExpect(status().isOk());
        mvc.perform(post("/api/service-provider/PostServiceProviderStateByUsername/sp1")
                        .param("eventType", "PROFILE_VIEW"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/service-provider/myRatings/4")).andExpect(status().isOk());

        when(serviceProviderRepository.findById(4L)).thenReturn(Optional.of(sp));
        when(serviceRepository.findByServiceProviderIdAndProviderFor(4L, "Electrician")).thenReturn(Optional.empty());
        Service svc = new Service();
        svc.setId(11L);
        when(serviceRepository.save(any(Service.class))).thenReturn(svc);
        when(serviceRepository.findAll()).thenReturn(Collections.singletonList(svc));
        when(serviceRepository.findById(11L)).thenReturn(Optional.of(svc));

        mvc.perform(post("/api/services/uploadServiceConsultant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceProviderId\":4,\"providerFor\":\"Electrician\",\"about\":\"Certified electrician\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
        mvc.perform(get("/api/services/getAllServices")).andExpect(status().isOk());
        mvc.perform(get("/api/services/getServiceById/11")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = { "CUSTOMER" })
    void serviceApiUploadForbiddenForNonProvider() throws Exception {
        mvc.perform(post("/api/services/uploadServiceConsultant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"serviceProviderId\":4,\"providerFor\":\"Electrician\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void reviewControllerEndpointsWork() throws Exception {
        Customer cust = new Customer();
        cust.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(cust));
        when(serviceProviderRepository.findById(4L)).thenReturn(Optional.of(new ServiceProvider()));
        when(ratingAndFeedbackRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ratingAndFeedbackRepository.findByServiceProviderId(4L)).thenReturn(Collections.emptyList());
        when(ratingAndFeedbackRepository.findBySellerId(2L)).thenReturn(Collections.emptyList());

        mvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"providerId\":4,\"rating\":5,\"feedback\":\"Awesome\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/reviews/add")
                        .param("customerId", "1").param("providerId", "4").param("rating", "4"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/reviews/byProvider/4")).andExpect(status().isOk());
        mvc.perform(get("/api/reviews/bySeller/2")).andExpect(status().isOk());
    }
}
