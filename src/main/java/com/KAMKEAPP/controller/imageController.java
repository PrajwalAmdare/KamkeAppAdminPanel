/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.core.io.Resource
 *  org.springframework.core.io.UrlResource
 *  org.springframework.http.MediaType
 *  org.springframework.http.ResponseEntity
 *  org.springframework.http.ResponseEntity$BodyBuilder
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.RestController
 */
package com.KAMKEAPP.controller;

import com.KAMKEAPP.service.FileStorageService;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins={"*"}, allowedHeaders={"*"})
public class imageController {
    FileStorageService fileStorageService;
    @Value(value="${file.upload-dir}")
    private String uploadDir;

    @GetMapping(value={"/downloadFile/{fileName:.+}"})
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
        try {
            System.out.println("uploadDir >" + this.uploadDir);
            Path filePath = Paths.get(this.uploadDir, new String[0]).resolve(fileName).normalize();
            System.out.println("filePath >" + filePath);
            UrlResource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return ((ResponseEntity.BodyBuilder)ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).header("Content-Disposition", new String[]{"attachment; filename=\"" + resource.getFilename() + "\""})).body(resource);
            }
            return ResponseEntity.notFound().build();
        }
        catch (MalformedURLException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping(value={"/images/{fileName:.+}"})
    public ResponseEntity<Resource> getFile(@PathVariable String fileName) {
        try {
            System.out.println("uploadDir >" + this.uploadDir);
            Path filePath = Paths.get(this.uploadDir, new String[0]).resolve(fileName).normalize();
            System.out.println("filePath >" + filePath);
            UrlResource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                String contentType = "application/octet-stream";
                if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.endsWith(".bmp")) {
                    contentType = "image/bmp";
                }
                return ((ResponseEntity.BodyBuilder)ResponseEntity.ok().contentType(MediaType.parseMediaType((String)contentType)).header("Content-Disposition", new String[]{"inline; filename=\"" + resource.getFilename() + "\""})).body(resource);
            }
            return ResponseEntity.notFound().build();
        }
        catch (MalformedURLException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}


