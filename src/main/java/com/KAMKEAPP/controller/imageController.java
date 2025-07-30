package com.KAMKEAPP.controller;


import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.KAMKEAPP.service.FileStorageService;


@RestController
@CrossOrigin(origins = "*",allowedHeaders = "*")
public class imageController {
	
	FileStorageService fileStorageService;

 	@Value("${file.upload-dir}")
    private String uploadDir;
	
	 @GetMapping("/downloadFile/{fileName:.+}")
	    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
		 
		 try {
	        	System.out.println("uploadDir >"+uploadDir);
	            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
	            System.out.println("filePath >"+filePath);
	            
	            Resource resource = new UrlResource(filePath.toUri());

	            if (resource.exists()) {
	                return ResponseEntity.ok()
	                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
	                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
	                        .body(resource);
	            } else {
	                return ResponseEntity.notFound().build();
	            }
	        } catch (MalformedURLException e) {
	            return ResponseEntity.internalServerError().build();
	        }
	    }
	 
	 /*
	    @GetMapping("/file/{fileName:.+}")
	    public ResponseEntity<Resource> getFile(@PathVariable String fileName) {
	        try {
	        	System.out.println("uploadDir >"+uploadDir);
	            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
	            System.out.println("filePath >"+filePath);
	            
	            Resource resource = new UrlResource(filePath.toUri());

	            if (resource.exists()) {
	                return ResponseEntity.ok()
	                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
	                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
	                        .body(resource);
	            } else {
	                return ResponseEntity.notFound().build();
	            }
	        } catch (MalformedURLException e) {
	            return ResponseEntity.internalServerError().build();
	        }
	    }
	    */
	    
	    @GetMapping("/images/{fileName:.+}")
	    public ResponseEntity<Resource> getFile(@PathVariable String fileName) {
	        try {
	            System.out.println("uploadDir >" + uploadDir);
	            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
	            System.out.println("filePath >" + filePath);

	            Resource resource = new UrlResource(filePath.toUri());

	            if (resource.exists()) {
	                // Detect content type based on file extension
	                String contentType = "application/octet-stream"; // default fallback
	                if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
	                    contentType = "image/jpeg";
	                } else if (fileName.endsWith(".png")) {
	                    contentType = "image/png";
	                } else if (fileName.endsWith(".gif")) {
	                    contentType = "image/gif";
	                } else if (fileName.endsWith(".bmp")) {
	                    contentType = "image/bmp";
	                }

	                return ResponseEntity.ok()
	                        .contentType(MediaType.parseMediaType(contentType)) // Set correct content type
	                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"") // Ensure inline display
	                        .body(resource);
	            } else {
	                return ResponseEntity.notFound().build();
	            }
	        } catch (MalformedURLException e) {
	            return ResponseEntity.internalServerError().build();
	        }
	    }


}
