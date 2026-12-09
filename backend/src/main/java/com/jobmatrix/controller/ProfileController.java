package com.jobmatrix.controller;

import com.jobmatrix.model.CandidateProfile;
import com.jobmatrix.model.EmployerProfile;
import com.jobmatrix.service.CurrentUserService;
import com.jobmatrix.service.ProfileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;
    private final CurrentUserService currentUserService;

    public ProfileController(ProfileService profileService,
                             CurrentUserService currentUserService) {
        this.profileService = profileService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/candidate/{userId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CandidateProfile> getCandidateProfile(@PathVariable Long userId) {
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return ResponseEntity.status(403).body(null);
        }
        return profileService.getCandidateProfile(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/candidate/{userId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CandidateProfile> updateCandidateProfile(@PathVariable Long userId,
                                                                   @RequestBody CandidateProfile profile) {
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return ResponseEntity.status(403).body(null);
        }
        return profileService.updateCandidateProfile(userId, profile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping(value = "/candidate/{userId}/resume", consumes = "multipart/form-data")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<?> uploadResume(@PathVariable Long userId, @RequestParam("file") MultipartFile file) {
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return ResponseEntity.status(403).body("Access denied");
        }

        Object result = profileService.uploadResume(userId, file);
        if (result instanceof CandidateProfile) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/candidate/{userId}/resume/download")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long userId) {
        // Security check: only the authenticated user can download their own resume
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return ResponseEntity.status(403).build();
        }

        try {
            ProfileService.ResumeResponse response = profileService.downloadResume(userId);
            Resource resource = response.getResource();
            String contentType = response.getContentType();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + response.getFilename() + "\"")
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/employer/{userId}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<EmployerProfile> getEmployerProfile(@PathVariable Long userId) {
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return ResponseEntity.status(403).body(null);
        }
        return profileService.getEmployerProfile(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/employer/{userId}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<EmployerProfile> updateEmployerProfile(@PathVariable Long userId,
                                                                 @RequestBody EmployerProfile profile) {
        Long currentUserId = currentUserService.getCurrentUserId();
        if (currentUserId == null || !currentUserId.equals(userId)) {
            return ResponseEntity.status(403).body(null);
        }
        return profileService.updateEmployerProfile(userId, profile)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}