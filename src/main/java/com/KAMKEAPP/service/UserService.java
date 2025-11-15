package com.KAMKEAPP.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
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
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
import com.KAMKEAPP.model.User;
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
import com.KAMKEAPP.util.FileNameUtils;

@Service
public class UserService implements UserDetailsService {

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

	public UserService(JwtUtil jwtUtil, UserRepository userRepository, PasswordEncoder passwordEncoder,
			CustomerService customerService, ManufacturerService manufacturerService, SellerService sellerService,
			ServiceProviderService serviceProviderService, OtpService otpService,
			ServiceProviderRepository serviceProviderRepository, SellerRepository sellerRepository,
			CustomerRepository customerRepository, ManufacturerRepository manufacturerRepository) {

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

	@Value("${upload.directory}")
	private String uploadDirectory;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

		return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(),
				Collections.singleton(() -> user.getRole().name()) // Role-based access
		);
	}

	public Optional<User> findById(Long id) {
		return userRepository.findById(id);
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

	public boolean deletePlan(Long id) {
	    try {
	        if (!membershipPlanRepository.existsById(id)) {
	            return false; // plan not found
	        }
	        membershipPlanRepository.deleteById(id);
	        return true; // deleted successfully
	    } catch (Exception e) {
	        // log error if needed
	        return false; // deletion failed
	    }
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

	@Transactional
	public void saveProductsFromExcel(MultipartFile file, String username) throws IOException {
		try (InputStream in = file.getInputStream(); Workbook wb = new XSSFWorkbook(in)) {

			Sheet sheet = wb.getSheetAt(0);
			DataFormatter fmt = new DataFormatter();

			List<ProductInfoTemplate> products = new ArrayList<>();

			for (Row row : sheet) {
				// Skip header and title rows
				if (row.getRowNum() < 3)
					continue;

				// Stop if first cell (Sr no.) is empty — assume end of data
				if (fmt.formatCellValue(row.getCell(0)).trim().isEmpty())
					break;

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
				p.setProductUse(parseCommaSeparatedList(fmt.formatCellValue(row.getCell(9))));
				p.setProductDescription(fmt.formatCellValue(row.getCell(10)));
				p.setFeatures(parseCommaSeparatedList(fmt.formatCellValue(row.getCell(11))));
				p.setSpecifications(parseSpecifications(fmt.formatCellValue(row.getCell(12))));
				p.setWarranty(fmt.formatCellValue(row.getCell(13)));
				p.setMadeInCountry(fmt.formatCellValue(row.getCell(14)));
				p.setImageUrl(fmt.formatCellValue(row.getCell(15)));

				products.add(p);
			}

			if (products.isEmpty()) {
				throw new IllegalArgumentException("No valid product data found in the Excel sheet.");
			}

			productInfoTemplateRepository.saveAll(products);
		}
	}

	private List<Specification> parseSpecifications(String raw) {
		if (raw == null || raw.trim().isEmpty())
			return Collections.emptyList();

		return Arrays.stream(raw.split(";")).map(String::trim).filter(s -> !s.isEmpty()).map(pair -> {
			String[] parts = pair.split(",", 2); // ✅ split by comma now
			Specification spec = new Specification();
			spec.setSpecName(parts[0].trim());
			spec.setSpecValue(parts.length > 1 ? parts[1].trim() : "");
			return spec;
		}).collect(Collectors.toList());
	}

	private List<String> parseCommaSeparatedList(String raw) {
		if (raw == null || raw.trim().isEmpty())
			return Collections.emptyList();

		return Arrays.stream(raw.split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
	}

	private String getCellValue(Cell cell) {
		if (cell == null)
			return "";
		switch (cell.getCellType()) {
		case STRING:
			return cell.getStringCellValue();
		case NUMERIC:
			return String.valueOf((int) cell.getNumericCellValue());
		case BOOLEAN:
			return String.valueOf(cell.getBooleanCellValue());
		default:
			return "";
		}
	}

	public void generateExcelForBrandOwner(String username, HttpServletResponse response) throws Exception {
		List<ProductInfoTemplate> products = productInfoTemplateRepository.findByUsername(username);

		try (Workbook workbook = new XSSFWorkbook()) {
			Sheet sheet = workbook.createSheet("Products");

			// --- Create Styles ---
			CellStyle titleStyle = workbook.createCellStyle();
			Font titleFont = workbook.createFont();
			titleFont.setFontName("Calibri");
			titleFont.setFontHeightInPoints((short) 14);
			titleFont.setBold(true);
			titleStyle.setFont(titleFont);
			titleStyle.setAlignment(HorizontalAlignment.CENTER);
			titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

			CellStyle subTitleStyle = workbook.createCellStyle();
			Font subTitleFont = workbook.createFont();
			subTitleFont.setFontName("Calibri");
			subTitleFont.setFontHeightInPoints((short) 12);
			subTitleFont.setItalic(true);
			subTitleStyle.setFont(subTitleFont);
			subTitleStyle.setAlignment(HorizontalAlignment.CENTER);
			subTitleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

			CellStyle headerStyle = workbook.createCellStyle();
			Font headerFont = workbook.createFont();
			headerFont.setFontName("Calibri");
			headerFont.setFontHeightInPoints((short) 11);
			headerFont.setBold(true);
			headerStyle.setFont(headerFont);
			headerStyle.setAlignment(HorizontalAlignment.CENTER);
			headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

			// --- Create and Style Title Row ---
			sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 16));
			Row titleRow = sheet.createRow(0);
			Cell titleCell = titleRow.createCell(0);
			titleCell.setCellValue("KAMKE");
			titleCell.setCellStyle(titleStyle);

			// --- Create and Style Subtitle Row ---
			sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 16));
			Row subTitleRow = sheet.createRow(1);
			Cell subTitleCell = subTitleRow.createCell(0);
			subTitleCell.setCellValue("Product Information Template");
			subTitleCell.setCellStyle(subTitleStyle);

			// --- Header Row (matches your Excel exactly) ---
			Row headerRow = sheet.createRow(2);
			String[] headers = { "Sr No.", "Brand Name", "Product Name", "Model Number", "Product UOM",
					"Service Category", "Category", "Subcategory", "Product Type", "Product Use", "Product Description",
					"Features", "Specifications", "Warranty", "Made in Country", "Product Image URL" };
			for (int i = 0; i < headers.length; i++) {
				Cell cell = headerRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			// --- Data Rows ---
			int rowIdx = 3;
			int serial = 1;
			for (ProductInfoTemplate product : products) {
				Row row = sheet.createRow(rowIdx++);
				int col = 0;

				row.createCell(col++).setCellValue(serial++);
				row.createCell(col++).setCellValue(product.getBrandName());
				row.createCell(col++).setCellValue(product.getProductName());
				row.createCell(col++).setCellValue(product.getModelNumber());
				row.createCell(col++).setCellValue(product.getProductUOM());
				row.createCell(col++).setCellValue(product.getServiceCategory());
				row.createCell(col++).setCellValue(product.getCategory());
				row.createCell(col++).setCellValue(product.getSubCategory());
				row.createCell(col++).setCellValue(product.getProductType());
				row.createCell(col++).setCellValue(listToCommaSeparated(product.getProductUse()));
				row.createCell(col++).setCellValue(product.getProductDescription());
				row.createCell(col++).setCellValue(listToCommaSeparated(product.getFeatures()));
				row.createCell(col++).setCellValue(specListToString(product.getSpecifications()));
				row.createCell(col++).setCellValue(product.getWarranty());
				row.createCell(col++).setCellValue(product.getMadeInCountry()); // 🆕 New column
				row.createCell(col++).setCellValue(product.getImageUrl());
			}

			// Autosize all columns
			for (int i = 0; i < headers.length; i++) {
				sheet.autoSizeColumn(i);
			}

			// Set response headers
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setHeader("Content-Disposition", "attachment; filename=BrandOwner_" + username + "_Products.xlsx");

			try (ServletOutputStream out = response.getOutputStream()) {
				workbook.write(out);
			}
		}
	}

	private String listToCommaSeparated(List<String> list) {
		if (list == null || list.isEmpty())
			return "";
		return String.join(", ", list);
	}

	private String specListToString(List<Specification> specs) {
		if (specs == null || specs.isEmpty())
			return "";
		return specs.stream().map(spec -> spec.getSpecName() + ":" + spec.getSpecValue())
				.collect(Collectors.joining("; "));
	}

	public String saveBannerImage(MultipartFile file, String uploadDirectory) throws IOException {
		// Ensure upload directory exists
		File directory = new File(uploadDirectory);
		if (!directory.exists()) {
			directory.mkdirs();
		}

		// Ensure unique and sanitized filename
		String originalFilename = file.getOriginalFilename();
		String uniqueFileName = FileNameUtils.getUniqueFileName(originalFilename, uploadDirectory);
		Path filePath = Paths.get(uploadDirectory, uniqueFileName);

		// Save the file to the target location
		Files.copy(file.getInputStream(), filePath);

		// Save banner info to DB (Assumed model is Banner)
		Banner banner = new Banner();
		banner.setImage(uniqueFileName);
		bannerRepo.save(banner);

		return uniqueFileName; // Return the unique file name (to store or return to client)
	}

//feacth code
	public List<Banner> findAll() {
		// TODO Auto-generated method stub
		return bannerRepo.findAll();
	}

	public void deleteById(Long id) {
		// TODO Auto-generated method stub
		bannerRepo.deleteById(id);
	}

	public boolean existsById(Long id) {
		// TODO Auto-generated method stub
		return bannerRepo.existsById(id);
	}

	public Banner findBannerImageById(Long id) {
		// TODO Auto-generated method stub
		return bannerRepo.getById(id);
	}

	// Qualification methods
	public Qualification saveQualification(Qualification entity) {
		return qualificationRepository.save(entity);
	}

	public void deleteQualification(Long id) {
		qualificationRepository.deleteById(id);
	}

	public List<Qualification> getAllQualifications() {
		return qualificationRepository.findAll();
	}

	public Optional<Qualification> getQualificationById(Long id) {
		return qualificationRepository.findById(id);
	}

	// SellerType methods
	public SellerType saveSellerType(SellerType entity) {
		return sellerTypeRepository.save(entity);
	}

	public void deleteSellerType(Long id) {
		sellerTypeRepository.deleteById(id);
	}

	public List<SellerType> getAllSellerTypes() {
		return sellerTypeRepository.findAll();
	}

	public Optional<SellerType> getSellerTypeById(Long id) {
		return sellerTypeRepository.findById(id);
	}

	public void deleteByUsername(String username) {
		Optional<User> user = userRepository.findByUsername(username);
		user.ifPresent(value -> userRepository.delete(value));
	}

	@Transactional
	public void deleteByUsernameAndRole(String username, Role role) {
		Optional<User> user = userRepository.findByUsernameAndRole(username, role);
		if (user.isPresent()) {
			userRepository.deleteByUsernameAndRole(username, role);
		}
	}

	public TypeOfProfession saveTypeOfProfession(TypeOfProfession type) {
		return typeOfProfessionRepository.save(type);
	}

	public List<TypeOfProfessionDTO> getAllTypeOfProfession() {
		return typeOfProfessionRepository
				.findAll().stream().map(profession -> new TypeOfProfessionDTO(profession.getId(),
						profession.getTypeOfProfession(), profession.getServices().stream()
								.map(ServiceOrConsultantFor::getProviderFor).distinct().collect(Collectors.toList())))
				.collect(Collectors.toList());
	}

	public void deleteTypeOfProfessionById(Long id) {
		typeOfProfessionRepository.deleteById(id);
	}

	public ServiceOrConsultantFor saveServiceOrConsultantFor(ServiceOrConsultantFor service) {
		return serviceOrConsultantForRepository.save(service);
	}

	public List<ServiceOrConsultantFor> getAllServiceOrConsultantFor() {
		return serviceOrConsultantForRepository.findAll();
	}

	public void deleteServiceOrConsultantForById(Long id) {
		serviceOrConsultantForRepository.deleteById(id);
	}

	public Skills saveSkill(Skills skill) {
		return skillsRepository.save(skill);
	}

	public List<SkillsDTO> getAllSkills() {
		List<Skills> skills = skillsRepository.findAll();
		return skills.stream().map(SkillsDTO::new).collect(Collectors.toList());
	}

	public void deleteSkillById(Long id) {
		skillsRepository.deleteById(id);
	}

	public Expertise saveExpertise(Expertise expertise) {
		return expertiseRepository.save(expertise);
	}

	public List<ExpertiseDTO> getAllExpertise() {
		List<Expertise> expertiseList = expertiseRepository.findAll();
		return expertiseList.stream().map(ExpertiseDTO::new).collect(Collectors.toList());
	}

	public void deleteExpertiseById(Long id) {
		expertiseRepository.deleteById(id);
	}

	public List<ServiceOrConsultantFor> findByTypeOfProfessionId(Long typeId) {
		return serviceOrConsultantForRepository.findByTypeOfProfessionId(typeId);
	}

	

	public Optional<User> findByUsernameAndRole(String username, Role role) {
		// TODO Auto-generated method stub
		return userRepository.findByUsernameAndRole(username, role);
	}

	public Optional<User> findByMobileNoAndRole(String mobileNo, Role role) {
		// TODO Auto-generated method stub
		return userRepository.findByMobileNoAndRole(mobileNo, role);
	}

	public void deleteUser(Long id) {
		// TODO Auto-generated method stub
		userRepository.deleteById(id);
	}

	
	public List<Skills> findByServiceOrConsultantForId(Long serviceId) {
		// TODO Auto-generated method stub
		return skillsRepository.findByServiceId(serviceId);
	}

	public List<Expertise> findByServiceId(Long serviceId) {
		return expertiseRepository.findByServiceId(serviceId);
	}
	
	public List<MembershipDTO> getMembershipByServiceId(Long serviceId) {
	    List<MemberShip> memberList = memberShipRepo.findByServiceId(serviceId);
	    return memberList.stream()
	                     .map(MembershipDTO::new)  // convert each entity to DTO
	                     .collect(Collectors.toList());
	}


	/*
	 * public void save(Banner banner) { // TODO Auto-generated method stub
	 * bannerRepo.save(banner);
	 */

	public MemberShip saveMembership(MemberShip membership) {
		// TODO Auto-generated method stub
		return memberShipRepo.save(membership);
	}

	public List<MembershipDTO> getAllMemberShip() {
		// TODO Auto-generated method stub
		List<MemberShip> memberList = memberShipRepo.findAll();
		return memberList.stream().map(MembershipDTO::new).collect(Collectors.toList());
	}

	public void deleteMembershipById(Long id) {
		// TODO Auto-generated method stub
		memberShipRepo.deleteById(id);

	}

	public WorkIsFor saveWorkIsFor(WorkIsFor workisfor) {
		// TODO Auto-generated method stub
		return workIsForRepo.save(workisfor);
	}

	public InstallationWork saveInstallationWork(InstallationWork installationWork) {
		// TODO Auto-generated method stub
		return installationWorkRepo.save(installationWork);
	}

	public RepairingWork saveRepairingWork(RepairingWork repairingWork) {
		// TODO Auto-generated method stub
		return repairingWorkRepo.save(repairingWork);
	}

	public Consultancy saveConsultancy(Consultancy consultancy) {
		// TODO Auto-generated method stub
		return consultancyRepo.save(consultancy);
	}

	public List<WorkIsForDTO> getAllWorkIsFor() {
		// TODO Auto-generated method stub
		List<WorkIsFor> workList = workIsForRepo.findAll();
		return workList.stream().map(WorkIsForDTO::new).collect(Collectors.toList());
	}

	public List<InstallationWorkDTO> getAllInstallmentWork() {
		// TODO Auto-generated method stub
		List<InstallationWork> installmentList = installationWorkRepo.findAll();
		return installmentList.stream().map(InstallationWorkDTO::new).collect(Collectors.toList());
	}

	public List<RepairingWorkDTO> getAllRepairingWork() {
		// TODO Auto-generated method stub
		List<RepairingWork> repairingList = repairingWorkRepo.findAll();
		return repairingList.stream().map(RepairingWorkDTO::new).collect(Collectors.toList());
	}

	public List<ConsultancyDTO> getAllConsultancy() {
		// TODO Auto-generated method stub
		List<Consultancy> consultancyList = consultancyRepo.findAll();
		return consultancyList.stream().map(ConsultancyDTO::new).collect(Collectors.toList());
	}

	public void deleteWorkIsForById(Long id) {
		// TODO Auto-generated method stub
		workIsForRepo.deleteById(id);
	}

	public void deleteInstallmentWorkById(Long id) {
		// TODO Auto-generated method stub
		installationWorkRepo.deleteById(id);
	}

	public void deleteRepairingWorkById(Long id) {
		// TODO Auto-generated method stub
		repairingWorkRepo.deleteById(id);
	}

	public void deleteConsultancyById(Long id) {
		// TODO Auto-generated method stub
		consultancyRepo.deleteById(id);
	}

	public List<WorkIsFor> getAllForProfessionWorkIsFor(String providerFor) {
		return workIsForRepo.findByProviderFor(providerFor);
	}

	public List<InstallationWork> getAllForProfessionInstallmentWork(String providerFor) {
		// TODO Auto-generated method stub
		return installationWorkRepo.findByProviderFor(providerFor);
	}

	public List<RepairingWork> getAllForProfessionRepairingWork(String providerFor) {
		// TODO Auto-generated method stub
		return repairingWorkRepo.findByProviderFor(providerFor);
	}

	public List<Consultancy> getAllForProfessionConsultancy(String providerFor) {
		// TODO Auto-generated method stub
		return consultancyRepo.findByProviderFor(providerFor);

	}

	public void save(Banner banner) {
		// TODO Auto-generated method stub
		bannerRepo.save(banner);
	}

	// Step 1: Request OTP for mobile update
	public String requestMobileUpdate(Long userId, String newMobileNo, Role role) {
		Object user = getUserByIdAndRole(userId, role);

		// Check uniqueness for the role
		if (isMobileUsedByOther(userId, newMobileNo, role)) {
			throw new RuntimeException("Mobile number already linked to another " + role + ".");
		}

		// Send OTP
		boolean sent = otpService.sendOtp(newMobileNo);
		if (!sent) {
			throw new RuntimeException("Failed to send OTP. Try again later.");
		}

		return "OTP sent to " + newMobileNo;
	}

	// Step 2: Verify OTP and update mobile
	public Object verifyAndUpdateMobile(Long userId, String newMobileNo, String otp, Role role) {
		if (!otpService.verifyOtp(newMobileNo, otp, role)) {
			throw new RuntimeException("Invalid OTP");
		}

		Object user = getUserByIdAndRole(userId, role);
		setMobileForUser(user, newMobileNo);
		otpService.clearVerified(newMobileNo, role);

		return user;
	}

	// --- Helpers ---
	private Object getUserByIdAndRole(Long userId, Role role) {
		switch (role) {
		case SELLER:
			return sellerRepository.findById(userId).orElseThrow(() -> new RuntimeException("Seller not found"));
		case CUSTOMER:
			return customerRepository.findById(userId).orElseThrow(() -> new RuntimeException("Customer not found"));
		case SERVICE_PROVIDER:
			return serviceProviderRepository.findById(userId)
					.orElseThrow(() -> new RuntimeException("Service provider not found"));
		default:
			throw new RuntimeException("Unsupported role");
		}
	}

	private boolean isMobileUsedByOther(Long userId, String mobileNo, Role role) {
		switch (role) {
		case SELLER:
			return sellerRepository.existsByMobileNoAndIdNot(mobileNo, userId);
		case CUSTOMER:
			return customerRepository.existsByMobileNoAndIdNot(mobileNo, userId);
		case SERVICE_PROVIDER:
			return serviceProviderRepository.existsByMobileNoAndIdNot(mobileNo, userId);
		case MANUFACTURER:
			return manufacturerRepository.existsByMobileNoAndIdNot(mobileNo, userId);
		default:
			return false;
		}
	}

	private void setMobileForUser(Object user, String newMobileNo) {
		if (user instanceof Seller) {
			((Seller) user).setMobileNo(newMobileNo);
			sellerRepository.save((Seller) user);
		} else if (user instanceof Customer) {
			((Customer) user).setMobileNo(newMobileNo);
			customerRepository.save((Customer) user);
		} else if (user instanceof ServiceProvider) {
			((ServiceProvider) user).setMobileNo(newMobileNo);
			serviceProviderRepository.save((ServiceProvider) user);
		}
	}

	// ✅ Step 1: Send OTP for Forgot Password
	public String sendOtpForForgotPassword(String mobileNo, Role role) {
	    boolean exists = false;

	    // Check if user exists for given role
	    exists = userRepository.existsByMobileNoAndRole(mobileNo, role);

	    if (!exists) {
	        throw new RuntimeException("No user found with this mobile number for role: " + role);
	    }

	    // Send OTP
	    if (otpService.sendOtp(mobileNo)) {
	        return "OTP sent successfully to registered mobile number.";
	    } else {
	        throw new RuntimeException("Failed to send OTP. Please try again later.");
	    }
	}

	// ✅ Step 2: Verify OTP & Reset Password
	public String verifyOtpAndResetPassword(String mobileNo, String otp, String newPassword, Role role) {
	    if (!otpService.verifyOtp(mobileNo, otp, role)) {
	        throw new RuntimeException("Invalid or expired OTP.");
	    }

	    // Fetch from common credentials table
	    User userCredentials = userRepository.findByMobileNoAndRole(mobileNo, role)
	            .orElseThrow(() -> new RuntimeException("User not found for mobile number and role."));

	    // Update password
	    userCredentials.setPassword(passwordEncoder.encode(newPassword));
	    userRepository.save(userCredentials);

	    // Clear OTP after successful verification
	    otpService.clearVerified(mobileNo, role);

	    return "Password reset successfully.";
	}

	


}
