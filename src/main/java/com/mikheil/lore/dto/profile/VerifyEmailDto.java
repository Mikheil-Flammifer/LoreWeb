package com.mikheil.lore.dto.profile;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class VerifyEmailDto {
    @NotBlank
    private String email;

    @NotBlank
    private String code;
}
