package com.jobmatrix.service;

import com.jobmatrix.model.CandidateProfile;
import com.jobmatrix.model.EmployerProfile;
import com.jobmatrix.repository.CandidateProfileRepository;
import com.jobmatrix.repository.EmployerProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Service for user profile operations.
 *
 * <p>This service encapsulates all business logic related to:
 * <ul>
 *   <li>Managing candidate and employer profiles</li>
 *   <li>Resume upload and download</li>
 *   <li>Profile picture management</li>
 * </ul>
 */
@Service
public class ProfileService {

    private final CandidateProfileRepository candidateRepository;
    private final EmployerProfileRepository employerRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public ProfileService(CandidateProfileRepository candidateRepository,
                          EmployerProfileRepository employerRepository) {
        this.candidateRepository = candidateRepository;
        this.employerRepository = employerRepository;
    }

    /**
     * Get a candidate's profile.
     *
     * @param userId the user id
     * @return the candidate profile or empty
     */
    @Transactional(readOnly = true)
    public Optional<CandidateProfile> getCandidateProfile(Long userId) {
        return candidateRepository.findByUserId(userId);
    }

    /**
     * Update a candidate's profile.
     *
     * @param userId the user id
     * @param profile the profile data
     * @return the updated profile
     */
    @Transactional
    public Optional<CandidateProfile> updateCandidateProfile(Long userId, CandidateProfile profile) {
        return candidateRepository.findByUserId(userId).map(existing -> {
            existing.setFullName(profile.getFullName());
            existing.setTitle(profile.getTitle());
            existing.setBio(profile.getBio());
            existing.setPhone(profile.getPhone());
            existing.setSkills(profile.getSkills());
            existing.setYearsExperience(profile.getYearsExperience());
            return candidateRepository.save(existing);
        });
    }

    /**
     * Upload a resume for a candidate.
     *
     * @param userId the user id
     * @param file the resume file
     * @return the updated profile or error message
     */
    @Transactional
    public Object uploadResume(Long userId, MultipartFile file) {
        // Validate file is not empty
        if (file.isEmpty()) {
            return "Please select a file to upload";
        }

        // Validate file size (max 5MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            return "File size exceeds maximum limit of 5MB";
        }

        // Validate file type
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return "Invalid file";
        }

        String lowerFilename = originalFilename.toLowerCase();
        if (!lowerFilename.endsWith(".pdf") && !lowerFilename.endsWith(".doc") && !lowerFilename.endsWith(".docx")) {
            return "Invalid file type. Only PDF, DOC, and DOCX files are allowed";
        }

        // Create upload directory
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().resolve("resumes");
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            return "Failed to create upload directory";
        }

        String fileName = System.currentTimeMillis() + "_" + originalFilename.replace(" ", "_");
        Path filePath = uploadPath.resolve(fileName);
        try {
            Files.write(filePath, file.getBytes());
        } catch (IOException e) {
            return "Failed to upload file: " + e.getMessage();
        }

        // Save or update candidate profile
        CandidateProfile profile = candidateRepository.findByUserId(userId)
                .orElseGet(() -> {
                    CandidateProfile newProfile = new CandidateProfile();
                    newProfile.setUserId(userId);
                    return newProfile;
                });

        // Store relative path for portability
        profile.setResumePath("uploads/resumes/" + fileName);
        return candidateRepository.save(profile);
    }

    /**
     * Download a resume for a candidate.
     *
     * @param userId the user id (authenticated user)
     * @return the resume response containing resource and metadata
     * @throws RuntimeException if resume not found or access denied
     */
    @Transactional(readOnly = true)
    public ResumeResponse downloadResume(Long userId) {
        Optional<CandidateProfile> profileOpt = candidateRepository.findByUserId(userId);
        if (profileOpt.isEmpty() || profileOpt.get().getResumePath() == null) {
            throw new RuntimeException("Resume not found");
        }

        try {
            String resumePath = profileOpt.get().getResumePath();

            // Security: validate path doesn't escape upload directory
            if (resumePath.contains("..") || resumePath.startsWith("/")) {
                throw new RuntimeException("Access denied");
            }

            Path filePath = Paths.get(uploadDir).toAbsolutePath().resolve(resumePath);

            // Verify the resolved path is within the upload directory
            Path uploadDirPath = Paths.get(uploadDir).toAbsolutePath().resolve("resumes");
            if (!filePath.startsWith(uploadDirPath)) {
                throw new RuntimeException("Access denied");
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() && !resource.isReadable()) {
                throw new RuntimeException("Resume not found");
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            String filename = filePath.getFileName().toString();

            return new ResumeResponse(resource, contentType, filename);
        } catch (IOException e) {
            throw new RuntimeException("Failed to download resume: " + e.getMessage());
        }
    }

    /**
     * Get an employer's profile.
     *
     * @param userId the user id
     * @return the employer profile or empty
     */
    @Transactional(readOnly = true)
    public Optional<EmployerProfile> getEmployerProfile(Long userId) {
        return employerRepository.findByUserId(userId);
    }

    /**
     * Update an employer's profile.
     *
     * @param userId the user id
     * @param profile the profile data
     * @return the updated profile
     */
    @Transactional
    public Optional<EmployerProfile> updateEmployerProfile(Long userId, EmployerProfile profile) {
        return employerRepository.findByUserId(userId).map(existing -> {
            existing.setCompanyName(profile.getCompanyName());
            existing.setWebsite(profile.getWebsite());
            existing.setIndustry(profile.getIndustry());
            existing.setDescription(profile.getDescription());
            existing.setLocation(profile.getLocation());
            return employerRepository.save(existing);
        });
    }

    /**
     * Helper class to hold resume download response data.
     */
    public static class ResumeResponse {
        private final Resource resource;
        private final String contentType;
        private final String filename;

        public ResumeResponse(Resource resource, String contentType, String filename) {
            this.resource = resource;
            this.contentType = contentType;
            this.filename = filename;
        }

        public Resource getResource() {
            return resource;
        }

        public String getContentType() {
            return contentType;
        }

        public String getFilename() {
            return filename;
        }

        public String getContentDisposition() {
            return "attachment; filename=\"" + filename + "\"";
        }
    }
}