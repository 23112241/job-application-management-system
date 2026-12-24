package com.jobportal.service;

import com.jobportal.dto.ResumeResponse;
import com.jobportal.entity.Resume;
import com.jobportal.entity.User;
import com.jobportal.exception.InvalidResumeException;
import com.jobportal.exception.ResumeNotFoundException;
import com.jobportal.repository.ResumeRepository;
import com.jobportal.repository.UserRepository;
import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.Set;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;


@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public ResumeService(
            ResumeRepository resumeRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {

        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    public ResumeResponse uploadResume(
            MultipartFile file,
            String email) {

        validateFile(file);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new AccessDeniedException(
                    "Only job seekers can upload resumes");
        }

        String originalName =
                Paths.get(file.getOriginalFilename())
                        .getFileName().toString();

        String storedName =
                fileStorageService.storeFile(file);

        try {
            Resume resume = new Resume();

            resume.setOriginalFileName(originalName);
            resume.setStoredFileName(storedName);
            resume.setFileType(file.getContentType());
            resume.setFileSize(file.getSize());
            resume.setUploadedAt(LocalDateTime.now());
            resume.setUploadedBy(user);

            Resume saved = resumeRepository.save(resume);

            return mapToResponse(saved);

        } catch (RuntimeException ex) {
            fileStorageService.deleteFile(storedName);
            throw ex;
        }
    }

    public List<ResumeResponse> getMyResumes(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return resumeRepository
                .findByUploadedById(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public Resource downloadResume(
            Long resumeId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Resume resume = resumeRepository
                .findByIdAndUploadedById(resumeId, user.getId())
                .orElseThrow(() ->
                        new ResumeNotFoundException("Resume not found"));

        return fileStorageService.loadFile(
                resume.getStoredFileName());
    }

    public void deleteResume(Long resumeId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Resume resume = resumeRepository
                .findByIdAndUploadedById(resumeId, user.getId())
                .orElseThrow(() ->
                        new ResumeNotFoundException("Resume not found"));

        fileStorageService.deleteFile(resume.getStoredFileName());

        resumeRepository.delete(resume);
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidResumeException("Please select a file");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new InvalidResumeException(
                    "File size must not exceed 5 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.contains(".")) {
            throw new InvalidResumeException("Invalid filename");
        }

        String extension = filename.substring(
                filename.lastIndexOf(".") + 1
        ).toLowerCase();

        if (!Set.of("pdf", "doc", "docx").contains(extension)) {
            throw new InvalidResumeException(
                    "Only PDF, DOC and DOCX files are allowed");
        }

        validateFileSignature(file, extension);
    }

    private void validateFileSignature(
            MultipartFile file,
            String extension) {

        try {
            byte[] bytes = file.getBytes();

            boolean valid = switch (extension) {
                case "pdf" -> bytes.length >= 5
                        && new String(bytes, 0, 5)
                        .equals("%PDF-");

                case "doc" -> bytes.length >= 8
                        && Arrays.equals(
                        Arrays.copyOf(bytes, 8),
                        new byte[]{
                                (byte) 0xD0, (byte) 0xCF,
                                0x11, (byte) 0xE0,
                                (byte) 0xA1, (byte) 0xB1,
                                0x1A, (byte) 0xE1
                        });

                case "docx" -> bytes.length >= 4
                        && bytes[0] == 'P'
                        && bytes[1] == 'K';

                default -> false;
            };

            if (!valid) {
                throw new InvalidResumeException(
                        "File content does not match its extension");
            }

        } catch (IOException ex) {
            throw new InvalidResumeException("Could not validate file");
        }
    }

    private ResumeResponse mapToResponse(Resume resume) {

        return new ResumeResponse(
                resume.getId(),
                resume.getOriginalFileName(),
                resume.getFileType(),
                resume.getFileSize(),
                resume.getUploadedAt()
        );
    }
}