package com.KAMKEAPP.service;

import org.apache.poi.ss.usermodel.Workbook;

import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.jpa.repository.JpaRepository;

import com.KAMKEAPP.DTOs.ApiResponse;
import com.KAMKEAPP.DTOs.ConsultancyDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.InstallationWorkDTO;
import com.KAMKEAPP.DTOs.MembershipDTO;
import com.KAMKEAPP.DTOs.RepairingWorkDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.TypeOfProfessionDTO;
import com.KAMKEAPP.DTOs.WorkIsForDTO;
import com.KAMKEAPP.model.Banner;
import com.KAMKEAPP.model.Consultancy;
import com.KAMKEAPP.model.Expertise;
import com.KAMKEAPP.model.InstallationWork;
import com.KAMKEAPP.model.MemberShip;
import com.KAMKEAPP.model.SpecificRegistrationMaster;
import com.KAMKEAPP.model.TypeOfProfession;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.SellerType;
import com.KAMKEAPP.model.ServiceCategory;
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.model.WorkIsFor;
import com.KAMKEAPP.repo.BannerRepo;
import com.KAMKEAPP.repo.ConsultancyRepo;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.InstallationWorkRepo;
import com.KAMKEAPP.repo.MemberShipRepo;
import com.KAMKEAPP.repo.SpecificRegistrationMasterRepository;
import com.KAMKEAPP.repo.TypeOfProfessionRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.QualificationRepository;
import com.KAMKEAPP.repo.RepairingWorkRepo;
import com.KAMKEAPP.repo.SellerTypeRepository;
import com.KAMKEAPP.repo.ServiceCategoryRepository;
import com.KAMKEAPP.repo.ServiceOrConsultantForRepository;
import com.KAMKEAPP.repo.SkillsRepository;
import com.KAMKEAPP.repo.UserRepository;
import com.KAMKEAPP.repo.WorkIsForRepo;
import com.KAMKEAPP.util.FileNameUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;
import javax.transaction.Transactional;

import com.KAMKEAPP.model.ProductInfoTemplate;
import com.KAMKEAPP.model.Qualification;
import com.KAMKEAPP.model.RepairingWork;

import org.apache.poi.ss.usermodel.*;
import java.util.ArrayList;
import javax.servlet.ServletOutputStream;

@Service
public class UserService implements UserDetailsService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private MembershipPlanRepository membershipPlanRepository;

	@Autowired
	private ServiceCategoryRepository serviceCategoryRepository;

	@Autowired
	private ProductInfoTemplateRepository productInfoTemplateRepository;

	@Autowired
	BannerRepo bannerRepo;

	@Autowired
	private SpecificRegistrationMasterRepository specificRegistrationMasterRepository;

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

	public void deletePlan(Long id) {
		membershipPlanRepository.deleteById(id);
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

	public void saveProductsFromExcel(MultipartFile file, String username) throws Exception {
		InputStream inputStream = file.getInputStream();
		Workbook workbook = new XSSFWorkbook(inputStream);
		Sheet sheet = workbook.getSheetAt(0); // First sheet

		List<ProductInfoTemplate> productList = new ArrayList<>();

		for (Row row : sheet) {
			if (row.getRowNum() < 3)
				continue; // Skip header rows

			ProductInfoTemplate product = new ProductInfoTemplate();
			product.setUsername(username); // Track brand owner
			product.setBrandName(getCellValue(row.getCell(1)));
			product.setProductName(getCellValue(row.getCell(2)));
			product.setModelNumber(getCellValue(row.getCell(3)));
			product.setProductUOM(getCellValue(row.getCell(4)));
			product.setServiceCategory(getCellValue(row.getCell(5)));
			product.setCategory(getCellValue(row.getCell(6)));
			product.setSubCategory(getCellValue(row.getCell(7)));
			product.setProductType(getCellValue(row.getCell(8)));
			product.setProductUse(getCellValue(row.getCell(9)));
			product.setProductDescription(getCellValue(row.getCell(10)));
			product.setFeatures(getCellValue(row.getCell(11)));
			product.setSpecifications(getCellValue(row.getCell(12)));
			product.setWarranty(getCellValue(row.getCell(13)));
			product.setImageUrl(getCellValue(row.getCell(14)));

			productList.add(product);
		}

		workbook.close();
		productInfoTemplateRepository.saveAll(productList);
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
			// Title Style: Bold, Calibri, 14pt, Center
			CellStyle titleStyle = workbook.createCellStyle();
			Font titleFont = workbook.createFont();
			titleFont.setFontName("Calibri");
			titleFont.setFontHeightInPoints((short) 14);
			titleFont.setBold(true);
			titleStyle.setFont(titleFont);
			titleStyle.setAlignment(HorizontalAlignment.CENTER);
			titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

			// Subtitle Style: Italic, Calibri, 12pt, Center
			CellStyle subTitleStyle = workbook.createCellStyle();
			Font subTitleFont = workbook.createFont();
			subTitleFont.setFontName("Calibri");
			subTitleFont.setFontHeightInPoints((short) 12);
			subTitleFont.setItalic(true);
			subTitleStyle.setFont(subTitleFont);
			subTitleStyle.setAlignment(HorizontalAlignment.CENTER);
			subTitleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

			// Header Style: Bold, Calibri, 11pt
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

			// --- Header Row ---
			Row headerRow = sheet.createRow(2);
			String[] headers = { "Sr No.", "Brand Name", "Product Name", "Model Number", "Product UOM",
					"Service Category", "Category", "Subcategory", "Product Type", "Product Use", "Product Description",
					"Features", "Specifications", "Warranty", "Product Image URL" };
			for (int i = 0; i < headers.length; i++) {
				Cell cell = headerRow.createCell(i);
				cell.setCellValue(headers[i]);
				cell.setCellStyle(headerStyle);
			}

			// Data rows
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
				row.createCell(col++).setCellValue(product.getProductUse());
				row.createCell(col++).setCellValue(product.getProductDescription());
				row.createCell(col++).setCellValue(product.getFeatures());
				row.createCell(col++).setCellValue(product.getSpecifications());
				row.createCell(col++).setCellValue(product.getWarranty());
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

	// MemberServiceMaster methods
	public SpecificRegistrationMaster saveSpecificRegistrationMaster(SpecificRegistrationMaster entity) {
		return specificRegistrationMasterRepository.save(entity);
	}

	public void deleteSpecificRegistrationMaster(Long id) {
		specificRegistrationMasterRepository.deleteById(id);
	}

	public List<SpecificRegistrationMaster> getAllSpecificRegistrationMaster() {
		return specificRegistrationMasterRepository.findAll();
	}

	public Optional<SpecificRegistrationMaster> getSpecificRegistrationMasterById(Long id) {
		return specificRegistrationMasterRepository.findById(id);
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

	public void deleteByUsernameAndRole(String username, Role role) {
		Optional<User> user = userRepository.deleteByUsernameAndRole(username, role);
		user.ifPresent(value -> userRepository.delete(value));
	}

	public void deleteByUsernameAndRole(String username, String role) {
		userRepository.deleteByUsernameAndRole(username, role);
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

	public List<Skills> findByServiceOrConsultantForId(Long serviceId) {
		// TODO Auto-generated method stub
		return skillsRepository.findByServiceId(serviceId);
	}

	public List<Expertise> findByServiceId(Long serviceId) {
		return expertiseRepository.findByServiceId(serviceId);
	}

	public boolean verifyOtp(String mobileNo, String otp) {
		// In real-world, check OTP from DB or cache
		return "123456".equals(otp); // temporary dummy OTP
	}

	public Optional<User> findByUsernameAndRole(String username, Role role) {
		// TODO Auto-generated method stub
		return userRepository.findByUsernameAndRole(username, role);
	}

	public Optional<User> findByMobileNoAndRole(String mobileNo, Role role) {
		// TODO Auto-generated method stub
		return userRepository.findByMobileNoAndRole(mobileNo, role);
	}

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
}
