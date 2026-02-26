package com.mikheil.lore.service.profile;


import com.mikheil.lore.dto.profile.ProfileRequestDto;
import com.mikheil.lore.dto.profile.ProfileResponseDto;
import com.mikheil.lore.dto.profile.accountVerification.VerificationResponseDto;
import org.springframework.http.ResponseEntity;

public interface ProfileService {
    ProfileResponseDto createProfile(ProfileRequestDto request);

    ProfileResponseDto getProfile(String email);

    ResponseEntity<?> login(ProfileRequestDto request);

    void sendResetOtp(String email);

    void resetPassword(String email, String otp, String newPassword);

    VerificationResponseDto generateVerificationOtp(String email);

    VerificationResponseDto verifyOtp(String email, String userSubmittedOtp);
}
