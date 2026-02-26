package com.mikheil.lore.dto.profile.accountVerification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerificationResponseDto {
    private String email;
    private String message;
    private LocalDateTime verifiedAt = LocalDateTime.now();

    public VerificationResponseDto(String email, String message) {
        this.email = email;
        this.message = message;
        this.verifiedAt = LocalDateTime.now();
    }
}