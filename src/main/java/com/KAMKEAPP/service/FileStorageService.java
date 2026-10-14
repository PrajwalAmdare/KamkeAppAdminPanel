/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.core.io.Resource
 *  org.springframework.core.io.UrlResource
 *  org.springframework.stereotype.Service
 *  org.springframework.util.StringUtils
 *  org.springframework.web.multipart.MultipartFile
 */
package com.KAMKEAPP.service;

import com.KAMKEAPP.util.FileStorageException;
import com.KAMKEAPP.util.MyFileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    private final Path fileStorageLocation;

    @Autowired
    public FileStorageService(@Value(value="${file.upload-dir}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir, new String[0]).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation, new FileAttribute[0]);
            logger.info("File storage location set to: {}", this.fileStorageLocation.toString());
        }
        catch (Exception ex) {
            throw new RuntimeException("Could not create upload directory!", ex);
        }
    }

    public String storeFile(MultipartFile file, String fileName) {
        String finalName = fileName == null ? "" : fileName;
        if (finalName.contains("..") || finalName.contains("/") || finalName.contains("\\")) {
            throw new FileStorageException("Invalid file path: " + finalName);
        }
        try {
            Path targetLocation = this.fileStorageLocation.resolve(finalName).normalize();
            if (!targetLocation.getParent().equals(this.fileStorageLocation)) {
                throw new FileStorageException("Invalid file path: " + finalName);
            }
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File saved at: {}", targetLocation.toString());
            return finalName;
        }
        catch (IOException ex) {
            throw new FileStorageException("Could not store file " + finalName, ex);
        }
    }

    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            UrlResource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            }
            throw new MyFileNotFoundException("File not found " + fileName);
        }
        catch (IOException ex) {
            throw new MyFileNotFoundException("File not found " + fileName, ex);
        }
    }

    public void deleteFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return;
        }
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
            logger.info("Deleted file: {}", filePath.toString());
        }
        catch (IOException ex) {
            throw new FileStorageException("Could not delete file " + fileName, ex);
        }
    }

    public String generateUniqueFilename(String originalFilename, String prefix) {
        if (originalFilename == null || originalFilename.contains("..")
                || originalFilename.contains("/") || originalFilename.contains("\\")
                || prefix == null || prefix.contains("..") || prefix.contains("/") || prefix.contains("\\")) {
            throw new IllegalArgumentException("Invalid file name");
        }
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension == null || extension.trim().isEmpty()) {
            throw new IllegalArgumentException("File extension is required");
        }
        return prefix + "_" + UUID.randomUUID() + "." + extension;
    }
}


