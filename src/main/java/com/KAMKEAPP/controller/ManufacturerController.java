package com.KAMKEAPP.controller;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.service.CustomerService;
import com.KAMKEAPP.service.ManufacturerService;
import com.KAMKEAPP.service.SellerService;
import com.KAMKEAPP.service.ServiceProviderService;
import com.KAMKEAPP.service.UserService;

@RestController
@RequestMapping("/api/manufacturer")
@PreAuthorize("hasAuthority('MANUFACTURER')")
public class ManufacturerController {

	@Autowired
	private CustomerService customerService;

	@Autowired
	private ManufacturerService manufacturerService;

	@Autowired
	private SellerService sellerService;

	@Autowired
	private ServiceProviderService serviceProviderService;

	@Autowired
	private UserService userService;
    
    @PostMapping("/uploadProductInfoTemplate")
	public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
			@RequestParam("username") String username) {
		try {
			userService.saveProductsFromExcel(file, username);
			return ResponseEntity.ok("File uploaded and data saved successfully for Brand Owner: " + username);
		} catch (Exception e) {
			return ResponseEntity.status(500).body("Error: " + e.getMessage());
		}
	}

	@GetMapping("/downloadProductInfoTemplateByUsername/{username}")
	public void downloadFile(@PathVariable String username, HttpServletResponse response) throws Exception {
		userService.generateExcelForBrandOwner(username, response);
	}
}

