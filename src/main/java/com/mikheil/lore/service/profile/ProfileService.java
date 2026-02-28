package com.mikheil.lore.service.profile;


import com.mikheil.lore.dto.profile.ProfileRequestDto;
import com.mikheil.lore.dto.profile.ProfileResponseDto;
import com.mikheil.lore.dto.profile.accountVerification.VerificationResponseDto;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;

public interface ProfileService {
    ProfileResponseDto createProfile(ProfileRequestDto request);

    ProfileResponseDto getProfile(String email);

    ResponseEntity<?> login(ProfileRequestDto request);

    ResponseEntity<?> logout(HttpServletResponse response);

    ResponseEntity<?> sendResetOtp(String email);

    ResponseEntity<?> resetPassword(String email, String otp, String newPassword);

    ResponseEntity<?> generateVerificationOtp(String email);

    ResponseEntity<?> verifyOtp(String email, String userSubmittedOtp);
}
