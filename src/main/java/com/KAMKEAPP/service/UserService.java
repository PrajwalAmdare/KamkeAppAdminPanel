/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.ServletOutputStream
 *  javax.servlet.http.HttpServletResponse
 *  javax.transaction.Transactional
 *  org.apache.poi.ss.usermodel.Cell
 *  org.apache.poi.ss.usermodel.CellStyle
 *  org.apache.poi.ss.usermodel.DataFormatter
 *  org.apache.poi.ss.usermodel.Font
 *  org.apache.poi.ss.usermodel.HorizontalAlignment
 *  org.apache.poi.ss.usermodel.Row
 *  org.apache.poi.ss.usermodel.Sheet
 *  org.apache.poi.ss.usermodel.VerticalAlignment
 *  org.apache.poi.ss.util.CellRangeAddress
 *  org.apache.poi.xssf.usermodel.XSSFWorkbook
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.Lazy
 *  org.springframework.security.core.GrantedAuthority
 *  org.springframework.security.core.userdetails.User
 *  org.springframework.security.core.userdetails.UserDetails
 *  org.springframework.security.core.userdetails.UserDetailsService
 *  org.springframework.security.core.userdetails.UsernameNotFoundException
 *  org.springframework.security.crypto.password.PasswordEncoder
 *  org.springframework.stereotype.Service
 *  org.springframework.web.multipart.MultipartFile
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.DTOs.ConsultancyDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.InstallationWorkDTO;
import com.KAMKEAPP.DTOs.MembershipDTO;
import com.KAMKEAPP.DTOs.RepairingWorkDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.TypeOfProfessionDTO;
import com.KAMKEAPP.DTOs.WorkIsForDTO;
import com.KAMKEAPP.controller.AuthController;
import com.KAMKEAPP.model.Banner;
import com.KAMKEAPP.model.Consultancy;
import com.KAMKEAPP.model.Customer;
import com.KAMKEAPP.model.Expertise;
import com.KAMKEAPP.model.InstallationWork;
import com.KAMKEAPP.model.MemberShip;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.model.Qualification;
import com.KAMKEAPP.model.RepairingWork;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.Seller;
import com.KAMKEAPP.model.SellerType;
import com.KAMKEAPP.model.ServiceCategory;
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.ServiceProvider;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.Specification;
import com.KAMKEAPP.model.TypeOfProfession;
import com.KAMKEAPP.model.WorkIsFor;
import com.KAMKEAPP.repo.BannerRepo;
import com.KAMKEAPP.repo.ConsultancyRepo;
import com.KAMKEAPP.repo.CustomerRepository;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.InstallationWorkRepo;
import com.KAMKEAPP.repo.ManufacturerRepository;
import com.KAMKEAPP.repo.MemberShipRepo;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.QualificationRepository;
import com.KAMKEAPP.repo.RepairingWorkRepo;
import com.KAMKEAPP.repo.SellerRepository;
import com.KAMKEAPP.repo.SellerTypeRepository;
import com.KAMKEAPP.repo.ServiceCategoryRepository;
import com.KAMKEAPP.repo.ServiceOrConsultantForRepository;
import com.KAMKEAPP.repo.ServiceProviderRepository;
import com.KAMKEAPP.repo.SkillsRepository;
import com.KAMKEAPP.repo.TypeOfProfessionRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WorkIsForRepo;
import com.KAMKEAPP.securityConfig.JwtUtil;
import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.OtpService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.util.FileNameUtils;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService
implements UserDetailsService {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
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
    private MembershipPlanRepository membershipPlanRepository;
    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;
    @Autowired
    private ProductInfoTemplateRepository productInfoTemplateRepository;
    @Autowired
    BannerRepo bannerRepo;
    @Autowired
    private QualificationRepository qualificationRepository;
    @Autowired
    private SellerTypeRepository sellerTypeRepository;
    @Autowired
    private TypeOfProfessionRepository typeOfProfessionRepository;
    @Autowired
    private ServiceOrConsultantForRepository serviceOrConsultantForRepository;
    @Autowired
    private SkillsRepository skillsRepository;
    @Autowired
    private ExpertiseRepository expertiseRepository;
    @Autowired
    private MemberShipRepo memberShipRepo;
    @Autowired
    private WorkIsForRepo workIsForRepo;
    @Autowired
    private InstallationWorkRepo installationWorkRepo;
    @Autowired
    private RepairingWorkRepo repairingWorkRepo;
    @Autowired
    private ConsultancyRepo consultancyRepo;
    @Value(value="${upload.directory}")
    private String uploadDirectory;

    public UserService(JwtUtil jwtUtil, UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder, CustomerService customerService, ManufacturerService manufacturerService, SellerService sellerService, ServiceProviderService serviceProviderService, OtpService otpService, ServiceProviderRepository serviceProviderRepository, SellerRepository sellerRepository, CustomerRepository customerRepository, ManufacturerRepository manufacturerRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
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

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        com.KAMKEAPP.model.User user = findSafeUserByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return toUserDetails(user);
    }

    public UserDetails loadUserByUsernameAndRole(String username, Role role) {
        if (username == null || role == null) {
            return null;
        }
        return findByUsernameAndRole(username, role).map(this::toUserDetails).orElse(null);
    }

    public UserDetails loadUserById(Long userId) {
        if (userId == null) {
            return null;
        }
        return this.userRepository.findById(userId).map(this::toUserDetails).orElse(null);
    }

    private UserDetails toUserDetails(com.KAMKEAPP.model.User user) {
        String password = user.getPassword() != null ? user.getPassword() : "";
        String authority = user.getRole() != null ? user.getRole().name() : Role.CUSTOMER.name();
        return new User(user.getUsername(), password,
                Collections.singleton((GrantedAuthority & Serializable) () -> authority));
    }

    private Optional<com.KAMKEAPP.model.User> findSafeUserByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        List<com.KAMKEAPP.model.User> matches = this.userRepository.findAllByUsername(username);
        if (matches != null && !matches.isEmpty()) {
            return matches.stream()
                    .max(java.util.Comparator
                            .comparingInt((com.KAMKEAPP.model.User u) ->
                                    u.getRole() != null && u.getRole() != Role.CUSTOMER ? 1 : 0)
                            .thenComparing(u -> u.getId() != null ? u.getId() : 0L));
        }
        return this.userRepository.findByUsername(username);
    }

    public Optional<com.KAMKEAPP.model.User> findById(Long id) {
        return this.userRepository.findById(id);
    }

    public Optional<com.KAMKEAPP.model.User> findByUsername(String username) {
        return findSafeUserByUsername(username);
    }

    public com.KAMKEAPP.model.User save(com.KAMKEAPP.model.User user) {
        return (com.KAMKEAPP.model.User)this.userRepository.save(user);
    }

    public List<MembershipPlan> getAllPlans() {
        return this.membershipPlanRepository.findAll();
    }

    public void savePlan(MembershipPlan plan) {
        this.membershipPlanRepository.save(plan);
    }

    public void updatePlan(Long id, MembershipPlan updatedPlan) {
        MembershipPlan plan = this.membershipPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found with id: " + id));
        if (updatedPlan.getPlanFor() != null && !updatedPlan.getPlanFor().trim().isEmpty()) {
            plan.setPlanFor(updatedPlan.getPlanFor().trim());
        }
        if (updatedPlan.getPlanName() != null && !updatedPlan.getPlanName().trim().isEmpty()) {
            plan.setPlanName(updatedPlan.getPlanName().trim());
        }
        plan.setDescription(updatedPlan.getDescription() != null ? updatedPlan.getDescription().trim() : "");
        plan.setPrice(updatedPlan.getPrice());
        plan.setDurationInDays(updatedPlan.getDurationInDays());
        this.membershipPlanRepository.save(plan);
    }

    public boolean deletePlan(Long id) {
        if (!this.membershipPlanRepository.existsById(id)) {
            return false;
        }
        try {
            this.membershipPlanRepository.deleteById(id);
            return true;
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new IllegalStateException("Cannot delete membership plan because users are currently subscribed to it.", e);
        }
    }

    public MembershipPlan getPlanById(Long id) {
        return this.membershipPlanRepository.findById(id).orElse(null);
    }

    public List<ServiceCategory> getAllCategories() {
        return this.serviceCategoryRepository.findAll();
    }

    public ServiceCategory saveCategory(String categoryName, MultipartFile imageFile) throws IOException {
        this.ensureUploadDirectoryExists();
        String imageName = this.saveFile(imageFile);
        ServiceCategory category = new ServiceCategory();
        category.setCategoryName(categoryName);
        category.setCategoryImage(imageName);
        return (ServiceCategory)this.serviceCategoryRepository.save(category);
    }

    public ServiceCategory updateCategory(Long id, String categoryName, MultipartFile imageFile) throws IOException {
        Optional optionalCategory = this.serviceCategoryRepository.findById(id);
        if (optionalCategory.isPresent()) {
            ServiceCategory category = (ServiceCategory)optionalCategory.get();
            category.setCategoryName(categoryName);
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageName = this.saveFile(imageFile);
                category.setCategoryImage(imageName);
            }
            return (ServiceCategory)this.serviceCategoryRepository.save(category);
        }
        throw new RuntimeException("Category not found");
    }

    public void deleteCategory(Long id) {
        Optional optionalCategory = this.serviceCategoryRepository.findById(id);
        if (optionalCategory.isPresent()) {
            String imageName = ((ServiceCategory)optionalCategory.get()).getCategoryImage();
            this.deleteFile(imageName);
            this.serviceCategoryRepository.deleteById(id);
        }
    }

    private void ensureUploadDirectoryExists() {
        File directory = new File(this.uploadDirectory);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    private String saveFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        Path filePath = Paths.get(this.uploadDirectory, originalFilename);
        Files.copy(file.getInputStream(), filePath, new CopyOption[0]);
        return originalFilename;
    }

    private void deleteFile(String fileName) {
        Path filePath = Paths.get(this.uploadDirectory, fileName);
        try {
            Files.deleteIfExists(filePath);
        }
        catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + fileName);
        }
    }

    @Transactional
    public void saveProductsFromExcel(MultipartFile file, String username) throws IOException {
        try (InputStream in = file.getInputStream();
             XSSFWorkbook wb = new XSSFWorkbook(in);){
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();
            ArrayList<ProductInfoTemplate> products = new ArrayList<ProductInfoTemplate>();
            for (Row row : sheet) {
                if (row.getRowNum() < 3) continue;
                if (fmt.formatCellValue(row.getCell(0)).trim().isEmpty()) break;
                ProductInfoTemplate p = new ProductInfoTemplate();
                p.setUsername(username);
                p.setBrandName(fmt.formatCellValue(row.getCell(1)));
                p.setProductName(fmt.formatCellValue(row.getCell(2)));
                p.setModelNumber(fmt.formatCellValue(row.getCell(3)));
                p.setProductUOM(fmt.formatCellValue(row.getCell(4)));
                p.setServiceCategory(fmt.formatCellValue(row.getCell(5)));
                p.setCategory(fmt.formatCellValue(row.getCell(6)));
                p.setSubCategory(fmt.formatCellValue(row.getCell(7)));
                p.setProductType(fmt.formatCellValue(row.getCell(8)));
                p.setProductUse(this.parseCommaSeparatedList(fmt.formatCellValue(row.getCell(9))));
                p.setProductDescription(fmt.formatCellValue(row.getCell(10)));
                p.setFeatures(this.parseCommaSeparatedList(fmt.formatCellValue(row.getCell(11))));
                p.setSpecifications(this.parseSpecifications(fmt.formatCellValue(row.getCell(12))));
                p.setWarranty(fmt.formatCellValue(row.getCell(13)));
                p.setMadeInCountry(fmt.formatCellValue(row.getCell(14)));
                p.setImageUrl(fmt.formatCellValue(row.getCell(15)));
                products.add(p);
            }
            if (products.isEmpty()) {
                throw new IllegalArgumentException("No valid product data found in the Excel sheet.");
            }
            this.productInfoTemplateRepository.saveAll(products);
        }
    }

    private List<Specification> parseSpecifications(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(";")).map(String::trim).filter(s -> !s.isEmpty()).map(pair -> {
            String[] parts = pair.split(",", 2);
            Specification spec = new Specification();
            spec.setSpecName(parts[0].trim());
            spec.setSpecValue(parts.length > 1 ? parts[1].trim() : "");
            return spec;
        }).collect(Collectors.toList());
    }

    private List<String> parseCommaSeparatedList(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING: {
                return cell.getStringCellValue();
            }
            case NUMERIC: {
                return String.valueOf((int)cell.getNumericCellValue());
            }
            case BOOLEAN: {
                return String.valueOf(cell.getBooleanCellValue());
            }
        }
        return "";
    }

    public void generateExcelForBrandOwner(String username, HttpServletResponse response) throws Exception {
        List<ProductInfoTemplate> products = this.productInfoTemplateRepository.findByUsername(username);
        try (XSSFWorkbook workbook = new XSSFWorkbook();){
            Sheet sheet = workbook.createSheet("Products");
            CellStyle titleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setFontName("Calibri");
            titleFont.setFontHeightInPoints((short)14);
            titleFont.setBold(true);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            CellStyle subTitleStyle = workbook.createCellStyle();
            Font subTitleFont = workbook.createFont();
            subTitleFont.setFontName("Calibri");
            subTitleFont.setFontHeightInPoints((short)12);
            subTitleFont.setItalic(true);
            subTitleStyle.setFont(subTitleFont);
            subTitleStyle.setAlignment(HorizontalAlignment.CENTER);
            subTitleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setFontName("Calibri");
            headerFont.setFontHeightInPoints((short)11);
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 16));
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("KAMKE");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 16));
            Row subTitleRow = sheet.createRow(1);
            Cell subTitleCell = subTitleRow.createCell(0);
            subTitleCell.setCellValue("Product Information Template");
            subTitleCell.setCellStyle(subTitleStyle);
            Row headerRow = sheet.createRow(2);
            String[] headers = new String[]{"Sr No.", "Brand Name", "Product Name", "Model Number", "Product UOM", "Service Category", "Category", "Subcategory", "Product Type", "Product Use", "Product Description", "Features", "Specifications", "Warranty", "Made in Country", "Product Image URL"};
            for (int i = 0; i < headers.length; ++i) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowIdx = 3;
            int serial = 1;
            for (ProductInfoTemplate product : products) {
                Row row = sheet.createRow(rowIdx++);
                int col = 0;
                row.createCell(col++).setCellValue((double)serial++);
                row.createCell(col++).setCellValue(product.getBrandName());
                row.createCell(col++).setCellValue(product.getProductName());
                row.createCell(col++).setCellValue(product.getModelNumber());
                row.createCell(col++).setCellValue(product.getProductUOM());
                row.createCell(col++).setCellValue(product.getServiceCategory());
                row.createCell(col++).setCellValue(product.getCategory());
                row.createCell(col++).setCellValue(product.getSubCategory());
                row.createCell(col++).setCellValue(product.getProductType());
                row.createCell(col++).setCellValue(this.listToCommaSeparated(product.getProductUse()));
                row.createCell(col++).setCellValue(product.getProductDescription());
                row.createCell(col++).setCellValue(this.listToCommaSeparated(product.getFeatures()));
                row.createCell(col++).setCellValue(this.specListToString(product.getSpecifications()));
                row.createCell(col++).setCellValue(product.getWarranty());
                row.createCell(col++).setCellValue(product.getMadeInCountry());
                row.createCell(col++).setCellValue(product.getImageUrl());
            }
            for (int i = 0; i < headers.length; ++i) {
                sheet.autoSizeColumn(i);
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=BrandOwner_" + username + "_Products.xlsx");
            try (ServletOutputStream out = response.getOutputStream();){
                workbook.write((OutputStream)out);
            }
        }
    }

    private String listToCommaSeparated(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        return String.join((CharSequence)", ", list);
    }

    private String specListToString(List<Specification> specs) {
        if (specs == null || specs.isEmpty()) {
            return "";
        }
        return specs.stream().map(spec -> spec.getSpecName() + ":" + spec.getSpecValue()).collect(Collectors.joining("; "));
    }

    public String saveBannerImage(MultipartFile file, String uploadDirectory) throws IOException {
        File directory = new File(uploadDirectory);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String originalFilename = file.getOriginalFilename();
        String uniqueFileName = FileNameUtils.getUniqueFileName(originalFilename, uploadDirectory);
        Path filePath = Paths.get(uploadDirectory, uniqueFileName);
        Files.copy(file.getInputStream(), filePath, new CopyOption[0]);
        Banner banner = new Banner();
        banner.setImage(uniqueFileName);
        this.bannerRepo.save(banner);
        return uniqueFileName;
    }

    public List<Banner> findAll() {
        return this.bannerRepo.findAllByOrderByIdAsc();
    }

    public void deleteById(Long id) {
        this.bannerRepo.deleteById(id);
    }

    public boolean existsById(Long id) {
        return this.bannerRepo.existsById(id);
    }

    public Banner findBannerImageById(Long id) {
        return (Banner)this.bannerRepo.getById(id);
    }

    public Qualification saveQualification(Qualification entity) {
        return this.qualificationRepository.save(entity);
    }

    public void deleteQualification(Long id) {
        this.qualificationRepository.deleteById(id);
    }

    public List<Qualification> getAllQualifications() {
        return this.qualificationRepository.findAll();
    }

    public Optional<Qualification> getQualificationById(Long id) {
        return this.qualificationRepository.findById(id);
    }

    public SellerType saveSellerType(SellerType entity) {
        return this.sellerTypeRepository.save(entity);
    }

    public void deleteSellerType(Long id) {
        this.sellerTypeRepository.deleteById(id);
    }

    public List<SellerType> getAllSellerTypes() {
        return this.sellerTypeRepository.findAll();
    }

    public Optional<SellerType> getSellerTypeById(Long id) {
        return this.sellerTypeRepository.findById(id);
    }

    public void deleteByUsername(String username) {
        Optional<com.KAMKEAPP.model.User> user = findSafeUserByUsername(username);
        user.ifPresent(value -> this.userRepository.delete(value));
    }

    @Transactional
    public void deleteByUsernameAndRole(String username, Role role) {
        Optional<com.KAMKEAPP.model.User> user = findByUsernameAndRole(username, role);
        if (user.isPresent()) {
            this.userRepository.deleteByUsernameAndRole(username, role);
        }
    }

    public TypeOfProfession saveTypeOfProfession(TypeOfProfession type) {
        return (TypeOfProfession)this.typeOfProfessionRepository.save(type);
    }

    public List<TypeOfProfessionDTO> getAllTypeOfProfession() {
        return this.typeOfProfessionRepository.findAll().stream().map(profession -> new TypeOfProfessionDTO(profession.getId(), profession.getTypeOfProfession(), profession.getServices().stream().map(ServiceOrConsultantFor::getProviderFor).distinct().collect(Collectors.toList()))).collect(Collectors.toList());
    }

    public void deleteTypeOfProfessionById(Long id) {
        this.typeOfProfessionRepository.deleteById(id);
    }

    public TypeOfProfession findTypeOfProfessionById(Long id) {
        return this.typeOfProfessionRepository.findById(id).orElse(null);
    }

    public ServiceOrConsultantFor saveServiceOrConsultantFor(ServiceOrConsultantFor service) {
        return (ServiceOrConsultantFor)this.serviceOrConsultantForRepository.save(service);
    }

    public List<ServiceOrConsultantFor> getAllServiceOrConsultantFor() {
        return this.serviceOrConsultantForRepository.findAll();
    }

    public void deleteServiceOrConsultantForById(Long id) {
        this.serviceOrConsultantForRepository.deleteById(id);
    }

    public ServiceOrConsultantFor findServiceOrConsultantForById(Long id) {
        return this.serviceOrConsultantForRepository.findById(id).orElse(null);
    }

    public Skills saveSkill(Skills skill) {
        return (Skills)this.skillsRepository.save(skill);
    }

    public List<SkillsDTO> getAllSkills() {
        List<Skills> skills = this.skillsRepository.findAll();
        return skills.stream().map(SkillsDTO::new).collect(Collectors.toList());
    }

    public void deleteSkillById(Long id) {
        this.skillsRepository.deleteById(id);
    }

    public Expertise saveExpertise(Expertise expertise) {
        return (Expertise)this.expertiseRepository.save(expertise);
    }

    public List<ExpertiseDTO> getAllExpertise() {
        List<Expertise> expertiseList = this.expertiseRepository.findAll();
        return expertiseList.stream().map(ExpertiseDTO::new).collect(Collectors.toList());
    }

    public void deleteExpertiseById(Long id) {
        this.expertiseRepository.deleteById(id);
    }

    public List<ServiceOrConsultantFor> findByTypeOfProfessionId(Long typeId) {
        return this.serviceOrConsultantForRepository.findByTypeOfProfessionId(typeId);
    }

    public Optional<com.KAMKEAPP.model.User> findByUsernameAndRole(String username, Role role) {
        Optional<com.KAMKEAPP.model.User> first = this.userRepository.findFirstByUsernameAndRoleOrderByIdDesc(username, role);
        return first.isPresent() ? first : this.userRepository.findByUsernameAndRole(username, role);
    }

    public Optional<com.KAMKEAPP.model.User> findByMobileNoAndRole(String mobileNo, Role role) {
        Optional<com.KAMKEAPP.model.User> first = this.userRepository.findFirstByMobileNoAndRoleOrderByIdDesc(mobileNo, role);
        return first.isPresent() ? first : this.userRepository.findByMobileNoAndRole(mobileNo, role);
    }

    public void deleteUser(Long id) {
        this.userRepository.deleteById(id);
    }

    public List<Skills> findByServiceOrConsultantForId(Long serviceId) {
        return this.skillsRepository.findByServiceId(serviceId);
    }

    public List<Expertise> findByServiceId(Long serviceId) {
        return this.expertiseRepository.findByServiceId(serviceId);
    }

    public List<MembershipDTO> getMembershipByServiceId(Long serviceId) {
        List<MemberShip> memberList = this.memberShipRepo.findByServiceId(serviceId);
        return memberList.stream().map(MembershipDTO::new).collect(Collectors.toList());
    }

    public MemberShip saveMembership(MemberShip membership) {
        return (MemberShip)this.memberShipRepo.save(membership);
    }

    public List<MembershipDTO> getAllMemberShip() {
        List<MemberShip> memberList = this.memberShipRepo.findAll();
        return memberList.stream().map(MembershipDTO::new).collect(Collectors.toList());
    }

    public void deleteMembershipById(Long id) {
        this.memberShipRepo.deleteById(id);
    }

    public WorkIsFor saveWorkIsFor(WorkIsFor workisfor) {
        return (WorkIsFor)this.workIsForRepo.save(workisfor);
    }

    public InstallationWork saveInstallationWork(InstallationWork installationWork) {
        return (InstallationWork)this.installationWorkRepo.save(installationWork);
    }

    public RepairingWork saveRepairingWork(RepairingWork repairingWork) {
        return (RepairingWork)this.repairingWorkRepo.save(repairingWork);
    }

    public Consultancy saveConsultancy(Consultancy consultancy) {
        return (Consultancy)this.consultancyRepo.save(consultancy);
    }

    public List<WorkIsForDTO> getAllWorkIsFor() {
        List<WorkIsFor> workList = this.workIsForRepo.findAll();
        return workList.stream().map(WorkIsForDTO::new).collect(Collectors.toList());
    }

    public List<InstallationWorkDTO> getAllInstallmentWork() {
        List<InstallationWork> installmentList = this.installationWorkRepo.findAll();
        return installmentList.stream().map(InstallationWorkDTO::new).collect(Collectors.toList());
    }

    public List<RepairingWorkDTO> getAllRepairingWork() {
        List<RepairingWork> repairingList = this.repairingWorkRepo.findAll();
        return repairingList.stream().map(RepairingWorkDTO::new).collect(Collectors.toList());
    }

    public List<ConsultancyDTO> getAllConsultancy() {
        List<Consultancy> consultancyList = this.consultancyRepo.findAll();
        return consultancyList.stream().map(ConsultancyDTO::new).collect(Collectors.toList());
    }

    public void deleteWorkIsForById(Long id) {
        this.workIsForRepo.deleteById(id);
    }

    public void deleteInstallmentWorkById(Long id) {
        this.installationWorkRepo.deleteById(id);
    }

    public void deleteRepairingWorkById(Long id) {
        this.repairingWorkRepo.deleteById(id);
    }

    public void deleteConsultancyById(Long id) {
        this.consultancyRepo.deleteById(id);
    }

    public List<WorkIsFor> getAllForProfessionWorkIsFor(String providerFor) {
        return this.workIsForRepo.findByProviderFor(providerFor);
    }

    public List<InstallationWork> getAllForProfessionInstallmentWork(String providerFor) {
        return this.installationWorkRepo.findByProviderFor(providerFor);
    }

    public List<RepairingWork> getAllForProfessionRepairingWork(String providerFor) {
        return this.repairingWorkRepo.findByProviderFor(providerFor);
    }

    public List<Consultancy> getAllForProfessionConsultancy(String providerFor) {
        return this.consultancyRepo.findByProviderFor(providerFor);
    }

    public void save(Banner banner) {
        this.bannerRepo.save(banner);
    }

    public String requestMobileUpdate(Long userId, String newMobileNo, Role role) {
        Object user = this.getUserByIdAndRole(userId, role);
        if (user == null) {
            throw new RuntimeException((role) + " not found with ID: " + userId);
        }
        if (this.isMobileUsedByOther(userId, newMobileNo, role)) {
            throw new RuntimeException("Mobile number already linked to another " + (role) + ".");
        }
        boolean sent = this.otpService.sendOtp(newMobileNo, role);
        if (!sent) {
            throw new RuntimeException("Failed to send OTP. Try again later.");
        }
        return "OTP sent to " + newMobileNo;
    }

    public Object verifyAndUpdateMobile(Long userId, String newMobileNo, String otp, Role role) {
        if (!this.otpService.verifyOtp(newMobileNo, otp, role)) {
            throw new RuntimeException("Invalid OTP");
        }
        Object user = this.getUserByIdAndRole(userId, role);
        this.setMobileForUser(user, newMobileNo);
        this.otpService.clearVerified(newMobileNo, role);
        return user;
    }

    private Object getUserByIdAndRole(Long userId, Role role) {
        switch (role) {
            case SELLER: {
                return this.sellerRepository.findById(userId).orElseThrow(() -> new RuntimeException("Seller not found"));
            }
            case CUSTOMER: {
                return this.customerRepository.findById(userId).orElseThrow(() -> new RuntimeException("Customer not found"));
            }
            case MANUFACTURER: {
                return this.manufacturerRepository.findById(userId).orElseThrow(() -> new RuntimeException("Manufacturer not found"));
            }
            case SERVICE_PROVIDER: {
                return this.serviceProviderRepository.findById(userId).orElseThrow(() -> new RuntimeException("Service provider not found"));
            }
        }
        throw new RuntimeException("Unsupported role");
    }

    private boolean isMobileUsedByOther(Long userId, String mobileNo, Role role) {
        switch (role) {
            case SELLER: {
                return this.sellerRepository.existsByMobileNoAndIdNot(mobileNo, userId);
            }
            case CUSTOMER: {
                return this.customerRepository.existsByMobileNoAndIdNot(mobileNo, userId);
            }
            case SERVICE_PROVIDER: {
                return this.serviceProviderRepository.existsByMobileNoAndIdNot(mobileNo, userId);
            }
            case MANUFACTURER: {
                return this.manufacturerRepository.existsByMobileNoAndIdNot(mobileNo, userId);
            }
        }
        return false;
    }

    private void setMobileForUser(Object user, String newMobileNo) {
        if (user instanceof Seller) {
            ((Seller)user).setMobileNo(newMobileNo);
            this.sellerRepository.save((Seller)user);
        } else if (user instanceof Customer) {
            ((Customer)user).setMobileNo(newMobileNo);
            this.customerRepository.save((Customer)user);
        } else if (user instanceof ServiceProvider) {
            ((ServiceProvider)user).setMobileNo(newMobileNo);
            this.serviceProviderRepository.save((ServiceProvider)user);
        }
    }

    public com.KAMKEAPP.model.User findUserByMobileNoAndRole(String mobileNo, Role role) {
        return findByMobileNoAndRole(mobileNo, role).orElseThrow(() -> new RuntimeException("No user found with this mobile number for role: " + (role)));
    }

    public String sendOtpForForgotPassword(String mobileNo, Role role) {
        this.findUserByMobileNoAndRole(mobileNo, role);
        if (this.otpService.sendPasswordResetOtp(mobileNo, role)) {
            return "OTP sent successfully";
        }
        throw new RuntimeException("Failed to send OTP. Please try again later.");
    }

    public String verifyOtpAndResetPassword(String mobileNo, String otp, String newPassword, Role role) {
        if (!this.otpService.verifyOtp(mobileNo, otp, role)) {
            throw new RuntimeException("Invalid or expired OTP.");
        }
        com.KAMKEAPP.model.User userCredentials = findByMobileNoAndRole(mobileNo, role).orElseThrow(() -> new RuntimeException("User not found for mobile number and role."));
        userCredentials.setPassword(this.passwordEncoder.encode((CharSequence)newPassword));
        this.userRepository.save(userCredentials);
        this.otpService.clearVerified(mobileNo, role);
        return "Password reset successfully.";
    }
}


