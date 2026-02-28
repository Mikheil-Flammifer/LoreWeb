package com.mikheil.lore.dto.profile.passwordReset;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PasswordResetRequestDto {
    @NotBlank(message = "new password required")
    private String newPassword;

    @NotBlank(message = "otp required")
    private String otp;

    @NotBlank(message = "email required")
    private String email;
}
