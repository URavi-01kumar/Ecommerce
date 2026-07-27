package com.ecommerce.user.controller;

import com.ecommerce.user.dto.AddressDto;
import com.ecommerce.user.dto.UserProfileRequest;
import com.ecommerce.user.dto.UserProfileResponse;
import com.ecommerce.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService userProfileService;

    @PostMapping
    public ResponseEntity<UserProfileResponse> createOrUpdateProfile(@Valid @RequestBody UserProfileRequest request) {
        UserProfileResponse response = userProfileService.createOrUpdateProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> getProfile(@PathVariable("userId") Long userId) {
        UserProfileResponse response = userProfileService.getProfileByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{userId}/addresses")
    public ResponseEntity<UserProfileResponse> addAddress(@PathVariable("userId") Long userId,
                                                           @Valid @RequestBody AddressDto addressDto) {
        UserProfileResponse response = userProfileService.addAddress(userId, addressDto);
        return ResponseEntity.ok(response);
    }
}
