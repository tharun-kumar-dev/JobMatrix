package com.jobmatrix.service;

import com.jobmatrix.model.CandidateProfile;
import com.jobmatrix.model.EmployerProfile;
import com.jobmatrix.repository.CandidateProfileRepository;
import com.jobmatrix.repository.EmployerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProfileService.
 * Tests candidate/employer profile management and resume upload/download.
 */
@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private CandidateProfileRepository candidateRepository;

    @Mock
    private EmployerProfileRepository employerRepository;

    @InjectMocks
    private ProfileService profileService;

    private CandidateProfile candidateProfile;
    private EmployerProfile employerProfile;

    @BeforeEach
    void setUp() {
        // Use ReflectionTestUtils to set uploadDir for testing
        // Since ProfileService uses @Value, it won't be injected in Mockito tests
        ReflectionTestUtils.setField(profileService, "uploadDir", "./test-uploads");

        candidateProfile = new CandidateProfile();
        candidateProfile.setId(1L);
        candidateProfile.setUserId(10L);
        candidateProfile.setFullName("John Doe");
        candidateProfile.setTitle("Software Engineer");
        candidateProfile.setSkills("Java, Spring");
        candidateProfile.setYearsExperience(5);

        employerProfile = new EmployerProfile();
        employerProfile.setId(1L);
        employerProfile.setUserId(20L);
        employerProfile.setCompanyName("Tech Corp");
        employerProfile.setIndustry("Technology");
    }

    // ==================== CANDIDATE PROFILE TESTS ====================

    @Test
    void getCandidateProfile_WhenExists_ReturnsProfile() {
        // Given
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidateProfile));

        // When
        Optional<CandidateProfile> result = profileService.getCandidateProfile(10L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFullName()).isEqualTo("John Doe");
        assertThat(result.get().getTitle()).isEqualTo("Software Engineer");
        verify(candidateRepository).findByUserId(10L);
    }

    @Test
    void getCandidateProfile_WhenNotExists_ReturnsEmpty() {
        // Given
        when(candidateRepository.findByUserId(99L)).thenReturn(Optional.empty());

        // When
        Optional<CandidateProfile> result = profileService.getCandidateProfile(99L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void updateCandidateProfile_WhenExists_UpdatesAndReturnsProfile() {
        // Given
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidateProfile));
        when(candidateRepository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        CandidateProfile updateData = new CandidateProfile();
        updateData.setFullName("Jane Smith");
        updateData.setTitle("Senior Software Engineer");
        updateData.setBio("Updated bio");
        updateData.setPhone("555-1234");
        updateData.setSkills("Java, Spring, AWS");
        updateData.setYearsExperience(7);

        // When
        Optional<CandidateProfile> result = profileService.updateCandidateProfile(10L, updateData);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFullName()).isEqualTo("Jane Smith");
        assertThat(result.get().getTitle()).isEqualTo("Senior Software Engineer");
        assertThat(result.get().getBio()).isEqualTo("Updated bio");
        assertThat(result.get().getPhone()).isEqualTo("555-1234");
        assertThat(result.get().getSkills()).isEqualTo("Java, Spring, AWS");
        assertThat(result.get().getYearsExperience()).isEqualTo(7);
        verify(candidateRepository).save(any(CandidateProfile.class));
    }

    @Test
    void updateCandidateProfile_WhenNotExists_ReturnsEmpty() {
        // Given
        when(candidateRepository.findByUserId(99L)).thenReturn(Optional.empty());

        // When
        Optional<CandidateProfile> result = profileService.updateCandidateProfile(99L, new CandidateProfile());

        // Then
        assertThat(result).isEmpty();
        verify(candidateRepository, never()).save(any());
    }

    // ==================== RESUME UPLOAD TESTS ====================

    @Test
    void uploadResume_WithEmptyFile_ReturnsErrorMessage() {
        // Given
        MultipartFile emptyFile = new MockMultipartFile("file", "empty.pdf", "application/pdf", new byte[0]);

        // When
        Object result = profileService.uploadResume(10L, emptyFile);

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Please select a file to upload");
    }

    @Test
    void uploadResume_WithFileTooLarge_ReturnsErrorMessage() {
        // Given
        byte[] largeContent = new byte[6 * 1024 * 1024]; // 6MB
        MultipartFile largeFile = new MockMultipartFile("file", "large.pdf", "application/pdf", largeContent);

        // When
        Object result = profileService.uploadResume(10L, largeFile);

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("File size exceeds maximum limit of 5MB");
    }

    @Test
    void uploadResume_WithNullFilename_ReturnsErrorMessage() {
        // Given
        MultipartFile file = mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(1024L);
        when(file.getOriginalFilename()).thenReturn(null);

        // When
        Object result = profileService.uploadResume(10L, file);

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Invalid file");
    }

    @Test
    void uploadResume_WithInvalidFileType_ReturnsErrorMessage() {
        // Given
        MultipartFile file = new MockMultipartFile("file", "resume.txt", "text/plain", "content".getBytes());

        // When
        Object result = profileService.uploadResume(10L, file);

        // Then
        assertThat(result).isInstanceOf(String.class);
        assertThat(result).isEqualTo("Invalid file type. Only PDF, DOC, and DOCX files are allowed");
    }

    @Test
    void uploadResume_WithValidPdf_UploadsAndReturnsProfile() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", "PDF content".getBytes());
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidateProfile));
        when(candidateRepository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Object result = profileService.uploadResume(10L, file);

        // Then
        assertThat(result).isInstanceOf(CandidateProfile.class);
        CandidateProfile updated = (CandidateProfile) result;
        assertThat(updated.getResumePath()).startsWith("uploads/resumes/");
        assertThat(updated.getResumePath()).endsWith(".pdf");
        verify(candidateRepository).save(any(CandidateProfile.class));
    }

    @Test
    void uploadResume_WithValidDocx_UploadsAndReturnsProfile() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("file", "resume.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "DOCX content".getBytes());
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidateProfile));
        when(candidateRepository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Object result = profileService.uploadResume(10L, file);

        // Then
        assertThat(result).isInstanceOf(CandidateProfile.class);
        CandidateProfile updated = (CandidateProfile) result;
        assertThat(updated.getResumePath()).startsWith("uploads/resumes/");
        assertThat(updated.getResumePath()).endsWith(".docx");
    }

    @Test
    void uploadResume_WithValidDoc_UploadsAndReturnsProfile() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("file", "resume.doc", "application/msword", "DOC content".getBytes());
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidateProfile));
        when(candidateRepository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Object result = profileService.uploadResume(10L, file);

        // Then
        assertThat(result).isInstanceOf(CandidateProfile.class);
        CandidateProfile updated = (CandidateProfile) result;
        assertThat(updated.getResumePath()).startsWith("uploads/resumes/");
        assertThat(updated.getResumePath()).endsWith(".doc");
    }

    @Test
    void uploadResume_WhenNoExistingProfile_CreatesNewProfile() throws IOException {
        // Given
        MultipartFile file = new MockMultipartFile("file", "resume.pdf", "application/pdf", "PDF content".getBytes());
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.empty());
        when(candidateRepository.save(any(CandidateProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        Object result = profileService.uploadResume(10L, file);

        // Then
        assertThat(result).isInstanceOf(CandidateProfile.class);
        CandidateProfile updated = (CandidateProfile) result;
        assertThat(updated.getUserId()).isEqualTo(10L);
        assertThat(updated.getResumePath()).startsWith("uploads/resumes/");
    }

    // ==================== RESUME DOWNLOAD TESTS ====================

    @Test
    void downloadResume_WhenNoProfile_ThrowsException() {
        // Given
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> profileService.downloadResume(10L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Resume not found");
    }

    @Test
    void downloadResume_WhenNoResumePath_ThrowsException() {
        // Given
        CandidateProfile noResume = new CandidateProfile();
        noResume.setUserId(10L);
        noResume.setResumePath(null);
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(noResume));

        // When / Then
        assertThatThrownBy(() -> profileService.downloadResume(10L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Resume not found");
    }

    @Test
    void downloadResume_WithPathTraversalAttempt_ThrowsAccessDenied() {
        // Given
        CandidateProfile malicious = new CandidateProfile();
        malicious.setUserId(10L);
        malicious.setResumePath("../../etc/passwd");
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(malicious));

        // When / Then
        assertThatThrownBy(() -> profileService.downloadResume(10L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Access denied");
    }

    @Test
    void downloadResume_WithAbsolutePath_ThrowsAccessDenied() {
        // Given
        CandidateProfile malicious = new CandidateProfile();
        malicious.setUserId(10L);
        malicious.setResumePath("/absolute/path");
        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(malicious));

        // When / Then
        assertThatThrownBy(() -> profileService.downloadResume(10L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Access denied");
    }

    // ==================== EMPLOYER PROFILE TESTS ====================

    @Test
    void getEmployerProfile_WhenExists_ReturnsProfile() {
        // Given
        when(employerRepository.findByUserId(20L)).thenReturn(Optional.of(employerProfile));

        // When
        Optional<EmployerProfile> result = profileService.getEmployerProfile(20L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCompanyName()).isEqualTo("Tech Corp");
        verify(employerRepository).findByUserId(20L);
    }

    @Test
    void updateEmployerProfile_WhenExists_UpdatesAndReturnsProfile() {
        // Given
        when(employerRepository.findByUserId(20L)).thenReturn(Optional.of(employerProfile));
        when(employerRepository.save(any(EmployerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployerProfile updateData = new EmployerProfile();
        updateData.setCompanyName("New Tech Corp");
        updateData.setWebsite("https://newtech.com");
        updateData.setIndustry("Software");
        updateData.setDescription("New description");
        updateData.setLocation("New York");

        // When
        Optional<EmployerProfile> result = profileService.updateEmployerProfile(20L, updateData);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCompanyName()).isEqualTo("New Tech Corp");
        assertThat(result.get().getWebsite()).isEqualTo("https://newtech.com");
        assertThat(result.get().getIndustry()).isEqualTo("Software");
        assertThat(result.get().getDescription()).isEqualTo("New description");
        assertThat(result.get().getLocation()).isEqualTo("New York");
        verify(employerRepository).save(any(EmployerProfile.class));
    }

    @Test
    void updateEmployerProfile_WhenNotExists_ReturnsEmpty() {
        // Given
        when(employerRepository.findByUserId(99L)).thenReturn(Optional.empty());

        // When
        Optional<EmployerProfile> result = profileService.updateEmployerProfile(99L, new EmployerProfile());

        // Then
        assertThat(result).isEmpty();
        verify(employerRepository, never()).save(any());
    }
}