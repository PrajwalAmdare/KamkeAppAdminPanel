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
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.ExpertiseDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.SkillsDTO;
import com.KAMKEAPP.DTOs.TypeOfProfessionDTO;
import com.KAMKEAPP.model.Banner;
import com.KAMKEAPP.model.Expertise;
import com.KAMKEAPP.model.SpecificRegistrationMaster;
import com.KAMKEAPP.model.TypeOfProfession;
import com.KAMKEAPP.model.MembershipPlan;
import com.KAMKEAPP.model.Role;
import com.KAMKEAPP.model.SellerType;
import com.KAMKEAPP.model.ServiceCategory;
import com.KAMKEAPP.model.ServiceOrConsultantFor;
import com.KAMKEAPP.model.Skills;
import com.KAMKEAPP.model.User;
import com.KAMKEAPP.repo.BannerRepo;
import com.KAMKEAPP.repo.ExpertiseRepository;
import com.KAMKEAPP.repo.SpecificRegistrationMasterRepository;
import com.KAMKEAPP.repo.TypeOfProfessionRepository;
import com.KAMKEAPP.repo.MembershipPlanRepository;
import com.KAMKEAPP.repo.ProductInfoTemplateRepository;
import com.KAMKEAPP.repo.QualificationRepository;
import com.KAMKEAPP.repo.SellerTypeRepository;
import com.KAMKEAPP.repo.ServiceCategoryRepository;
import com.KAMKEAPP.repo.ServiceOrConsultantForRepository;
import com.KAMKEAPP.repo.SkillsRepository;
import com.KAMKEAPP.repo.UserRepository;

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
    

    @Value("${upload.directory}")
	private String uploadDirectory;
    

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singleton(() -> user.getRole().name()) // Role-based access
        );
    }
    
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    public Optional<User> findByUsernameAndRole(String username, Role role) {
		// TODO Auto-generated method stub
		return userRepository.findByUsernameAndRole(username, role);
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
            if (row.getRowNum() < 3) continue; // Skip header rows

            ProductInfoTemplate product = new ProductInfoTemplate();
            product.setUsername(username);// Track brand owner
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
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }
    
    public void generateExcelForBrandOwner(String username, HttpServletResponse response) throws Exception {
        List<ProductInfoTemplate> products = productInfoTemplateRepository.findByUsername(username);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Products");

        // Create Header Rows
        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("KAMKE");
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 14));

        Row subTitleRow = sheet.createRow(1);
        subTitleRow.createCell(0).setCellValue("Product Information Template");
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 14));

        Row headerRow = sheet.createRow(2);
        String[] headers = {"Sr no.", "Brand Name", "Product Name", "Model Number", "Product UOM",
                "Service Category", "Category", "Subcategory", "Product Type",
                "Product Use", "Product Description", "Features",
                "Specifications", "Warranty", "Images"};

        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        // Populate Data
        int rowIdx = 3;
        int serialNumber = 1;
        for (ProductInfoTemplate product : products) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(serialNumber++);
            row.createCell(1).setCellValue(product.getBrandName());
            row.createCell(2).setCellValue(product.getProductName());
            row.createCell(3).setCellValue(product.getModelNumber());
            row.createCell(4).setCellValue(product.getProductUOM());
            row.createCell(5).setCellValue(product.getServiceCategory());
            row.createCell(6).setCellValue(product.getCategory());
            row.createCell(7).setCellValue(product.getSubCategory());
            row.createCell(8).setCellValue(product.getProductType());
            row.createCell(9).setCellValue(product.getProductUse());
            row.createCell(10).setCellValue(product.getProductDescription());
            row.createCell(11).setCellValue(product.getFeatures());
            row.createCell(12).setCellValue(product.getSpecifications());
            row.createCell(13).setCellValue(product.getWarranty());
            row.createCell(14).setCellValue(product.getImageUrl());
        }

        // Set response headers
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=BrandOwner_" + username + "_Products.xlsx");

        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
    }


    public String saveBannerImage(MultipartFile file, String uploadDirectory) throws IOException {
        // Ensure upload directory exists
        File directory = new File(uploadDirectory);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Get original filename and resolve duplicate names
        String originalFilename = file.getOriginalFilename();
        Path filePath = Paths.get(uploadDirectory, originalFilename);
        int counter = 1;
        while (Files.exists(filePath)) {
            originalFilename = addCounterToFilename(originalFilename, counter++);
            filePath = Paths.get(uploadDirectory, originalFilename);
        }

        // Save the file
        Files.copy(file.getInputStream(), filePath);

        // Save file info to DB
        Banner banner = new Banner();
        banner.setImage(originalFilename);
        bannerRepo.save(banner);

        return filePath.toString();
    }

    private String addCounterToFilename(String filename, int counter) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) {
            return filename + "_" + counter; // No extension
        }
        String name = filename.substring(0, dotIndex);
        String extension = filename.substring(dotIndex);
        return name + "_" + counter + extension;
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
        return typeOfProfessionRepository.findAll().stream()
            .map(profession -> new TypeOfProfessionDTO(
                profession.getId(),
                profession.getTypeOfProfession(),
                profession.getServices().stream()
                    .map(ServiceOrConsultantFor::getServiceOrConsultantFor)
                    .distinct()
                    .collect(Collectors.toList())
            ))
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
        return skillsRepository.findAll().stream()
                .map(skill -> new SkillsDTO(
                        skill.getId(),
                        skill.getSkillName(),
                        skill.getService().getServiceOrConsultantFor()
                ))
                .collect(Collectors.toList());
    }

    public void deleteSkillById(Long id) {
        skillsRepository.deleteById(id);
    }
    
	
	
	public Expertise saveExpertise(Expertise expertise) {
        return expertiseRepository.save(expertise);
    }

    public List<ExpertiseDTO> getAllExpertise() {
        return expertiseRepository.findAll().stream()
                .map(exp -> new ExpertiseDTO(
                        exp.getId(),
                        exp.getExpertiseName(),
                        exp.getService().getServiceOrConsultantFor()
                ))
                .collect(Collectors.toList());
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
}
    
	


