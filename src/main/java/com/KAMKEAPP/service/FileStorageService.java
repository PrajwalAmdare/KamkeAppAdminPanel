package com.KAMKEAPP.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.KAMKEAPP.util.FileStorageException;
import com.KAMKEAPP.util.FileStorageProperties;
import com.KAMKEAPP.util.MyFileNotFoundException;

@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    private final Path fileStorageLocation;

    @Autowired
    public FileStorageService(FileStorageProperties fileStorageProperties) {
        this.fileStorageLocation = Paths.get(fileStorageProperties.getUploadDir())
                                        .toAbsolutePath()
                                        .normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
            logger.info("File storage location set to: {}", this.fileStorageLocation.toString());
        } catch (Exception ex) {
            throw new FileStorageException("Could not create upload directory.", ex);
        }
    }

    public String storeFile(MultipartFile file, String fileName) {
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        if (originalFileName.contains("..")) {
            throw new FileStorageException("Invalid file path sequence: " + originalFileName);
        }

        String fileExtension = "";
        try {
            int dotIndex = originalFileName.lastIndexOf(".");
            if (dotIndex != -1) {
                fileExtension = originalFileName.substring(dotIndex);
            }
        } catch (Exception ignored) { }

        String finalName = fileName + fileExtension;

        try {
            Path targetLocation = this.fileStorageLocation.resolve(finalName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File saved at: {}", targetLocation.toString());
            return finalName;
        } catch (IOException ex) {
            throw new FileStorageException("Could not store file " + finalName, ex);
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
        } catch (IOException ex) {
            throw new MyFileNotFoundException("File not found " + fileName, ex);
        }
    }

    public void deleteFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) return;
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
            logger.info("Deleted file: {}", filePath.toString());
        } catch (IOException ex) {
            throw new FileStorageException("Could not delete file " + fileName, ex);
        }
    }

    public String generateUniqueFilename(String originalFilename, String prefix) {
        return prefix + "_" + System.currentTimeMillis();
    }
}
