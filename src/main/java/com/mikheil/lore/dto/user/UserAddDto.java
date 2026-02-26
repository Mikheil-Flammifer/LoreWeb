package com.mikheil.lore.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class UserAddDto {
    @NotBlank
    @JsonProperty("user_name")
    private String name;

    @NotBlank
    @Email
    @JsonProperty("user_email")
    private String email;

    @NotBlank
    @Size(min = 8)
    @JsonProperty("user_password")
    private String password;
}
