package com.ecommerce.user.service;

import com.ecommerce.user.dto.AddressDto;
import com.ecommerce.user.dto.UserProfileRequest;
import com.ecommerce.user.dto.UserProfileResponse;

public interface UserProfileService {

    UserProfileResponse createOrUpdateProfile(UserProfileRequest request);

    UserProfileResponse getProfileByUserId(Long userId);

    UserProfileResponse addAddress(Long userId, AddressDto addressDto);
}
