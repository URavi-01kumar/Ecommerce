package com.ecommerce.user.service;

import com.ecommerce.user.dto.AddressDto;
import com.ecommerce.user.dto.UserProfileRequest;
import com.ecommerce.user.dto.UserProfileResponse;
import com.ecommerce.user.entity.UserProfile;
import com.ecommerce.user.exception.ResourceNotFoundException;
import com.ecommerce.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceImplTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileServiceImpl userProfileService;

    private UserProfile sampleProfile;
    private UserProfileRequest profileRequest;

    @BeforeEach
    void setUp() {
        sampleProfile = UserProfile.builder()
                .id(1L)
                .userId(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phone("1234567890")
                .build();

        profileRequest = UserProfileRequest.builder()
                .userId(100L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phone("1234567890")
                .build();
    }

    @Test
    void createOrUpdateProfile_ShouldSaveProfile_WhenNewProfile() {
        when(userProfileRepository.findByUserId(100L)).thenReturn(Optional.empty());
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(sampleProfile);

        UserProfileResponse response = userProfileService.createOrUpdateProfile(profileRequest);

        assertThat(response).isNotNull();
        assertThat(response.getFirstName()).isEqualTo("John");
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void getProfileByUserId_ShouldThrowException_WhenNotFound() {
        when(userProfileRepository.findByUserId(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userProfileService.getProfileByUserId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User profile not found");
    }
}
