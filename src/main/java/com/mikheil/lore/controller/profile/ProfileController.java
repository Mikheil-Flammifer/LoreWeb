package com.mikheil.lore.controller.profile;


import com.mikheil.lore.dto.profile.ProfileRequestDto;
import com.mikheil.lore.dto.profile.ProfileResponseDto;
import com.mikheil.lore.dto.profile.accountVerification.VerificationRequestDto;
import com.mikheil.lore.dto.profile.accountVerification.VerificationResponseDto;
import com.mikheil.lore.dto.profile.passwordReset.PasswordResetRequestDto;
import com.mikheil.lore.service.mail.MailService;
import com.mikheil.lore.service.profile.ProfileService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final ProfileService profileService;
    private final MailService emailService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponseDto registerUser(
            @Valid @RequestBody ProfileRequestDto request) {
        ProfileResponseDto response = profileService.createProfile(request);
        return response;
    }

    @GetMapping("/profile")
    public ProfileResponseDto getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email){
        return profileService.getProfile(email);
    }

    @GetMapping("/is-authenticated")
    public ResponseEntity<Boolean> isAuthenticated(@CurrentSecurityContext(expression = "authentication?.name") String email){
        return ResponseEntity.ok(email != null);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody ProfileRequestDto request){
         ResponseEntity<?> response = profileService.login(request);
         return response;
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response){
        return profileService.logout(response);
    }

    @PostMapping("/reset-otp")
    public ResponseEntity<?> sendResetOtp(@RequestParam String mail){
        return profileService.sendResetOtp(mail);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody PasswordResetRequestDto request){
        return profileService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
    }

    @PostMapping("/verify-account")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> verifyAccount(@Valid @RequestBody VerificationRequestDto request){
        return profileService.generateVerificationOtp(request.getEmail());
    }

    @PostMapping("/verify-otp")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerificationRequestDto request) {
        return profileService.verifyOtp(request.getEmail(), request.getVerificationCode());
    }

    @GetMapping("/test")
    public String test(){
        return "Auth is working";
    }

}
