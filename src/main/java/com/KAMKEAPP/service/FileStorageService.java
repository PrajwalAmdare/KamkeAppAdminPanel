package com.KAMKEAPP.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.KAMKEAPP.util.FileStorageException;
import com.KAMKEAPP.util.FileStorageProperties;
import com.KAMKEAPP.util.MyFileNotFoundException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

	private final Path fileStorageLocation;

	@Autowired
	public FileStorageService(FileStorageProperties fileStorageProperties) {
		this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir()).toAbsolutePath().normalize();

		System.out.println("Upload Path: " + this.fileStorageLocation);
		try {
			Files.createDirectories(this.fileStorageLocation);
		} catch (Exception ex) {
			throw new FileStorageException("Could not create the directory where the uploaded files will be stored.",
					ex);
		}
	}

	public String storeFile(MultipartFile file, String fileName) {
		String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
		if (originalFileName.contains("..")) {
			throw new FileStorageException("Sorry! Filename contains invalid path sequence " + originalFileName);
		}
		if (originalFileName.isEmpty() || originalFileName.equals("")) {
			return "";
		}

		String fileExtension = "";
		try {
			fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
			System.out.println("fileExtension >" + fileExtension);
		} catch (Exception e) {
			fileExtension = "";
		}

		fileName = fileName + fileExtension;
		System.out.println("fileName >" + fileName);

		try {
			if (fileName.contains("..")) {
				throw new FileStorageException("Sorry! Filename contains invalid path sequence " + fileName);
			}
			Path targetLocation = this.fileStorageLocation.resolve(fileName);
			Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
			System.out.println("lenth >" + fileName.split("\\.").length);
			return fileName.split("\\.").length == 1 ? "" : fileName;
		} catch (IOException ex) {
			throw new FileStorageException("Could not store file " + fileName + ". Please try again!", ex);
		}
	}

	public Resource loadFileAsResource(String fileName) {
		try {
			Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
			Resource resource = new UrlResource(filePath.toUri());
			if (resource.exists()) {
				return resource;
			} else {
				throw new MyFileNotFoundException("File not found " + fileName);
			}
		} catch (MalformedURLException ex) {
			throw new MyFileNotFoundException("File not found " + fileName, ex);
		}
	}

	public static String ImagePath(String fileName) {
		String fileDownloadUri = "";
		if (fileName == null || fileName.equals("")) {
			return fileDownloadUri;
		}
		fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/downloadFile/").path(fileName)
				.toUriString();
		return fileDownloadUri;
	}

	public static String basePath() {
		String fileDownloadUri = "";
		fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/file/").toUriString();
		return fileDownloadUri;
	}

	public void deleteFile(String fileName) {
		if (fileName == null || fileName.trim().isEmpty()) {
			return; 
		}

		try {

			Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
			if (!filePath.startsWith(this.fileStorageLocation)) {
				throw new FileStorageException("Invalid path sequence in filename " + fileName);
			}
			Files.deleteIfExists(filePath);

		} catch (IOException ex) {
			throw new FileStorageException("Could not delete file " + fileName, ex);
		}
	}
	
	public String generateUniqueFilename(String originalFilename, String prefix) {

	    String timestamp = String.valueOf(System.currentTimeMillis());
	    return prefix + "_" + timestamp ;
	}


}