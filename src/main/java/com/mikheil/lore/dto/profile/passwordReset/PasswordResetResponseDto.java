package com.mikheil.lore.dto.profile.passwordReset;

import java.time.LocalDateTime;

public class PasswordResetResponseDto {
    private String email;
    private String message;
    private LocalDateTime verifiedAt = LocalDateTime.now();
}
