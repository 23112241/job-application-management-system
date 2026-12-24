package com.jobportal.service;

import com.jobportal.exception.InvalidResumeException;
import com.jobportal.exception.ResumeNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadPath;

    public FileStorageService(@Value("${app.file.upload-dir}") String uploadDir) {

        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(uploadPath);
        } catch (IOException ex) {
            throw new RuntimeException("Could not create upload directory", ex);
        }
    }

    public String storeFile(MultipartFile file) {

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new InvalidResumeException("Invalid filename");
        }
        String extension = getExtension(originalName);
        String storedFileName = UUID.randomUUID() + "." + extension;

        try {
            Path target = uploadPath.resolve(storedFileName).normalize();

            if (!target.startsWith(uploadPath)) {
                throw new InvalidResumeException("Invalid file path");
            }

            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return storedFileName;
        } catch (IOException ex) {
            throw new RuntimeException("File upload failed", ex);
        }
    }
    public Resource loadFile(String storedFileName) {

        try {
            Path filePath = uploadPath.resolve(storedFileName).normalize();

            if (!filePath.startsWith(uploadPath)) {
                throw new InvalidResumeException("Invalid file path");
            }
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResumeNotFoundException("File not found");
            }
            return resource;

        } catch (MalformedURLException ex) {
            throw new RuntimeException("Could not read file", ex);
        }
    }

    public void deleteFile(String storedFileName) {

        try {
            Path filePath = uploadPath.resolve(storedFileName).normalize();

            if (!filePath.startsWith(uploadPath)) {
                throw new InvalidResumeException("Invalid file path");
            }
            Files.deleteIfExists(filePath);

        } catch (IOException ex) {
            throw new RuntimeException("Could not delete file", ex);
        }
    }

    private String getExtension(String filename) {
        int index = filename.lastIndexOf(".");
        if (index == -1) {
            throw new InvalidResumeException("File extension missing");
        }
        return filename.substring(index + 1).toLowerCase();
    }
}
